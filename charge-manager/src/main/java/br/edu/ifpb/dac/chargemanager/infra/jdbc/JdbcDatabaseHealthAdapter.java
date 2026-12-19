package br.edu.ifpb.dac.chargemanager.infra.jdbc;

import br.edu.ifpb.dac.chargemanager.business.port.DatabaseHealthPort;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class JdbcDatabaseHealthAdapter implements DatabaseHealthPort {

    private final DataSource dataSource;

    public JdbcDatabaseHealthAdapter(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public boolean isHealthy() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1");
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() && resultSet.getInt(1) == 1;
        } catch (SQLException exception) {
            return false;
        }
    }
}
