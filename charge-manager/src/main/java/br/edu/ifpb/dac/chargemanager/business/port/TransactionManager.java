package br.edu.ifpb.dac.chargemanager.business.port;

public interface TransactionManager {

    <T> T executeInTransaction(TransactionalOperation<T> operation);
}
