package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;
import ar.edu.utn.frba.ddsi.logistica.repositories.DepositoRepository;
import dev.morphia.Datastore;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DepositoRepositoryImpl implements DepositoRepository {

    private final Datastore datastore;

    public DepositoRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public Optional<Deposito> obtener() {

        return Optional.ofNullable(datastore.find(Deposito.class).first());
    }

    @Override
    public Deposito guardar(Deposito deposito) {
        datastore.save(deposito);
        return deposito;
    }

    @Override
    public void eliminar() {

        datastore.find(Deposito.class).delete();
    }
}