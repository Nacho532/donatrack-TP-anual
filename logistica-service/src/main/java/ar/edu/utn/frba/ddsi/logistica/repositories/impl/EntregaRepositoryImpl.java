package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.EntregaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class EntregaRepositoryImpl implements EntregaRepository {
    private final Datastore datastore;

    public EntregaRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public Optional<Entrega> findById(ObjectId id) {
        return Optional.ofNullable(datastore.find(Entrega.class).filter(Filters.eq("_id", id)).first());
    }

    @Override
    public Entrega save(Entrega entrega) {
        datastore.save(entrega);
        return entrega;
    }
}