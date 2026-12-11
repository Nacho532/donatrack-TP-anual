package ar.edu.utn.frba.ddsi.incentivos.services;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Ejecuta un aviso recién cuando la transacción en curso se confirma, para no anunciar algo (una insignia,
 * un ranking) que después se deshace. Sin transacción activa, lo ejecuta en el momento.
 */
final class DespuesDelCommit {

    private DespuesDelCommit() {
    }

    static void ejecutar(Runnable aviso) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    aviso.run();
                }
            });
        } else {
            aviso.run();
        }
    }
}
