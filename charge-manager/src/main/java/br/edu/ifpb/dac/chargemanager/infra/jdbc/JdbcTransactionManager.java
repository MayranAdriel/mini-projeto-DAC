package br.edu.ifpb.dac.chargemanager.infra.jdbc;

import br.edu.ifpb.dac.chargemanager.business.exception.PersistenceException;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionManager;
import br.edu.ifpb.dac.chargemanager.business.port.TransactionalOperation;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class JdbcTransactionManager implements TransactionManager {

    private final DataSource dataSource;
    private final JdbcConnectionHolder connectionHolder;

    public JdbcTransactionManager(DataSource dataSource, JdbcConnectionHolder connectionHolder) {
        this.dataSource = dataSource;
        this.connectionHolder = connectionHolder;
    }

    @Override
    public <T> T executeInTransaction(TransactionalOperation<T> operation) {
        if (connectionHolder.current().isPresent()) {
            return operation.execute();
        }

        Connection connection = acquireConnection();
        try {
            connection.setAutoCommit(false);
            connectionHolder.bind(connection);
            T result = operation.execute();
            connection.commit();
            return result;
        } catch (RuntimeException runtimeException) {
            rollback(connection, runtimeException);
            throw runtimeException;
        } catch (Exception checkedException) {
            rollback(connection, checkedException);
            throw new PersistenceException("Transaction execution failed", checkedException);
        } finally {
            connectionHolder.unbind();
            restoreAndClose(connection);
        }
    }

    private Connection acquireConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLException exception) {
            throw new PersistenceException("Failed to open JDBC connection", exception);
        }
    }

    private void rollback(Connection connection, Exception originalException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }

    private void restoreAndClose(Connection connection) {
        try {
            if (!connection.isClosed()) {
                connection.setAutoCommit(true);
                connection.close();
            }
        } catch (SQLException ignored) {
        }
    }
}
