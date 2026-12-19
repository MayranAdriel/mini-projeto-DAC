package br.edu.ifpb.dac.chargemanager.business.port;

@FunctionalInterface
public interface TransactionalOperation<T> {

    T execute();
}
