package br.edu.ifpb.dac.chargemanager.infra.jdbc;

import br.edu.ifpb.dac.chargemanager.business.domain.Charge;
import br.edu.ifpb.dac.chargemanager.business.domain.ChargeStatus;
import br.edu.ifpb.dac.chargemanager.business.exception.PersistenceException;
import br.edu.ifpb.dac.chargemanager.business.port.ChargeRepository;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcChargeRepository implements ChargeRepository {

    private static final String COLUMNS =
            "id, customer_id, amount, due_date, description, status, "
            + "gateway_charge_id, pix_copy_paste, pix_qr_code_base64, invoice_url, created_at, updated_at";

    private static final String INSERT_SQL =
            "INSERT INTO charges (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE charges SET amount = ?, due_date = ?, description = ?, status = ?, "
            + "gateway_charge_id = ?, pix_copy_paste = ?, pix_qr_code_base64 = ?, invoice_url = ?, updated_at = ? "
            + "WHERE id = ?";

    private static final String SELECT_BY_ID_SQL =
            "SELECT " + COLUMNS + " FROM charges WHERE id = ?";

    private static final String SELECT_BY_GATEWAY_ID_SQL =
            "SELECT " + COLUMNS + " FROM charges WHERE gateway_charge_id = ?";

    private static final String COUNT_SQL =
            "SELECT COUNT(*) FROM charges";

    private final DataSource dataSource;
    private final JdbcConnectionHolder connectionHolder;

    public JdbcChargeRepository(DataSource dataSource, JdbcConnectionHolder connectionHolder) {
        this.dataSource = dataSource;
        this.connectionHolder = connectionHolder;
    }

    @Override
    public Charge save(Charge charge) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
                statement.setObject(1, charge.id());
                statement.setObject(2, charge.customerId());
                statement.setBigDecimal(3, charge.amount());
                statement.setDate(4, Date.valueOf(charge.dueDate()));
                statement.setString(5, charge.description());
                statement.setString(6, charge.status().name());
                statement.setString(7, charge.gatewayChargeId());
                statement.setString(8, charge.pixCopyPaste());
                statement.setString(9, charge.pixQrCodeBase64());
                statement.setString(10, charge.invoiceUrl());
                statement.setTimestamp(11, Timestamp.from(charge.createdAt()));
                statement.setTimestamp(12, Timestamp.from(charge.updatedAt()));
                statement.executeUpdate();
                return charge;
            }
        });
    }

    @Override
    public Charge update(Charge charge) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
                statement.setBigDecimal(1, charge.amount());
                statement.setDate(2, Date.valueOf(charge.dueDate()));
                statement.setString(3, charge.description());
                statement.setString(4, charge.status().name());
                statement.setString(5, charge.gatewayChargeId());
                statement.setString(6, charge.pixCopyPaste());
                statement.setString(7, charge.pixQrCodeBase64());
                statement.setString(8, charge.invoiceUrl());
                statement.setTimestamp(9, Timestamp.from(charge.updatedAt()));
                statement.setObject(10, charge.id());
                statement.executeUpdate();
                return charge;
            }
        });
    }

    @Override
    public Optional<Charge> findById(UUID id) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {
                statement.setObject(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public Optional<Charge> findByGatewayChargeId(String gatewayChargeId) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_GATEWAY_ID_SQL)) {
                statement.setString(1, gatewayChargeId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Charge> findAll(UUID customerId, ChargeStatus status) {
        return withConnection(connection -> {
            StringBuilder query = new StringBuilder("SELECT ").append(COLUMNS).append(" FROM charges WHERE 1=1");
            List<Object> params = new ArrayList<>();

            if (customerId != null) {
                query.append(" AND customer_id = ?");
                params.add(customerId);
            }
            if (status != null) {
                query.append(" AND status = ?");
                params.add(status.name());
            }
            query.append(" ORDER BY created_at DESC");

            try (PreparedStatement statement = connection.prepareStatement(query.toString())) {
                for (int index = 0; index < params.size(); index++) {
                    Object param = params.get(index);
                    if (param instanceof UUID uuidParam) {
                        statement.setObject(index + 1, uuidParam);
                    } else {
                        statement.setString(index + 1, param.toString());
                    }
                }
                try (ResultSet resultSet = statement.executeQuery()) {
                    List<Charge> charges = new ArrayList<>();
                    while (resultSet.next()) {
                        charges.add(mapRow(resultSet));
                    }
                    return charges;
                }
            }
        });
    }

    @Override
    public long count() {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(COUNT_SQL);
                 ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        });
    }

    private Charge mapRow(ResultSet resultSet) throws SQLException {
        return new Charge(
                resultSet.getObject("id", UUID.class),
                resultSet.getObject("customer_id", UUID.class),
                resultSet.getBigDecimal("amount"),
                resultSet.getDate("due_date").toLocalDate(),
                resultSet.getString("description"),
                ChargeStatus.valueOf(resultSet.getString("status")),
                resultSet.getString("gateway_charge_id"),
                resultSet.getString("pix_copy_paste"),
                resultSet.getString("pix_qr_code_base64"),
                resultSet.getString("invoice_url"),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getTimestamp("updated_at").toInstant()
        );
    }

    private <T> T withConnection(SqlCallback<T> callback) {
        Optional<Connection> bound = connectionHolder.current();
        if (bound.isPresent()) {
            try {
                return callback.apply(bound.get());
            } catch (SQLException exception) {
                throw new PersistenceException("Charge JDBC operation failed", exception);
            }
        }
        try (Connection standalone = dataSource.getConnection()) {
            return callback.apply(standalone);
        } catch (SQLException exception) {
            throw new PersistenceException("Charge JDBC operation failed", exception);
        }
    }

    @FunctionalInterface
    private interface SqlCallback<T> {
        T apply(Connection connection) throws SQLException;
    }
}
