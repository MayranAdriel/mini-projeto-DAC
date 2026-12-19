package br.edu.ifpb.dac.chargemanager.infra.jdbc;

import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.util.Optional;

@Component
public class JdbcConnectionHolder {

    private final ThreadLocal<Connection> activeConnection = new ThreadLocal<>();

    public void bind(Connection connection) {
        activeConnection.set(connection);
    }

    public Optional<Connection> current() {
        return Optional.ofNullable(activeConnection.get());
    }

    public void unbind() {
        activeConnection.remove();
    }
}
