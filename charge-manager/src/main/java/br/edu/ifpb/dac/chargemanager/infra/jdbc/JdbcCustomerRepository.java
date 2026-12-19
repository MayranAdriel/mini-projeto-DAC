package br.edu.ifpb.dac.chargemanager.infra.jdbc;

import br.edu.ifpb.dac.chargemanager.business.domain.Customer;
import br.edu.ifpb.dac.chargemanager.business.exception.PersistenceException;
import br.edu.ifpb.dac.chargemanager.business.port.CustomerRepository;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcCustomerRepository implements CustomerRepository {

    private static final String INSERT_SQL =
            "INSERT INTO customers (id, name, email, cpf, created_at) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL =
            "UPDATE customers SET name = ?, email = ? WHERE id = ?";
    private static final String SELECT_BY_ID_SQL =
            "SELECT id, name, email, cpf, created_at FROM customers WHERE id = ?";
    private static final String SELECT_BY_EMAIL_SQL =
            "SELECT id, name, email, cpf, created_at FROM customers WHERE email = ?";
    private static final String SELECT_BY_CPF_SQL =
            "SELECT id, name, email, cpf, created_at FROM customers WHERE cpf = ?";
    private static final String SELECT_ALL_SQL =
            "SELECT id, name, email, cpf, created_at FROM customers ORDER BY created_at DESC";
    private static final String COUNT_SQL =
            "SELECT COUNT(*) FROM customers";

    private final DataSource dataSource;
    private final JdbcConnectionHolder connectionHolder;

    public JdbcCustomerRepository(DataSource dataSource, JdbcConnectionHolder connectionHolder) {
        this.dataSource = dataSource;
        this.connectionHolder = connectionHolder;
    }

    @Override
    public Customer save(Customer customer) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
                statement.setObject(1, customer.id());
                statement.setString(2, customer.name());
                statement.setString(3, customer.email());
                statement.setString(4, customer.cpf());
                statement.setTimestamp(5, Timestamp.from(customer.createdAt()));
                statement.executeUpdate();
                return customer;
            }
        });
    }

    @Override
    public Customer update(Customer customer) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
                statement.setString(1, customer.name());
                statement.setString(2, customer.email());
                statement.setObject(3, customer.id());
                statement.executeUpdate();
                return customer;
            }
        });
    }

    @Override
    public Optional<Customer> findById(UUID id) {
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
    public Optional<Customer> findByEmail(String email) {
        return querySingleByText(SELECT_BY_EMAIL_SQL, email);
    }

    @Override
    public Optional<Customer> findByCpf(String cpf) {
        return querySingleByText(SELECT_BY_CPF_SQL, cpf);
    }

    @Override
    public List<Customer> findAll() {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
                 ResultSet resultSet = statement.executeQuery()) {
                List<Customer> customers = new ArrayList<>();
                while (resultSet.next()) {
                    customers.add(mapRow(resultSet));
                }
                return customers;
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

    private Optional<Customer> querySingleByText(String sql, String parameter) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, parameter);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
                }
            }
        });
    }

    private Customer mapRow(ResultSet resultSet) throws SQLException {
        return new Customer(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("cpf"),
                resultSet.getTimestamp("created_at").toInstant()
        );
    }

    private <T> T withConnection(SqlCallback<T> callback) {
        Optional<Connection> bound = connectionHolder.current();
        if (bound.isPresent()) {
            try {
                return callback.apply(bound.get());
            } catch (SQLException exception) {
                throw new PersistenceException("Customer JDBC operation failed", exception);
            }
        }
        try (Connection standalone = dataSource.getConnection()) {
            return callback.apply(standalone);
        } catch (SQLException exception) {
            throw new PersistenceException("Customer JDBC operation failed", exception);
        }
    }

    @FunctionalInterface
    private interface SqlCallback<T> {
        T apply(Connection connection) throws SQLException;
    }
}
