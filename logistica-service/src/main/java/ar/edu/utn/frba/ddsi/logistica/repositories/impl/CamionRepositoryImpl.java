package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CamionRepositoryImpl implements CamionRepository {

    private final Datastore datastore;

    public CamionRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public Optional<Camion> findById(ObjectId id) {
        return Optional.ofNullable(datastore.find(Camion.class).filter(Filters.eq("_id", id)).first());
    }

    @Override
    public Camion save(Camion camion) {
        datastore.save(camion);
        return camion;
    }
    @Override
    public void delete(Camion camion) {
        datastore.delete(camion);
    }

    @Override
    public List<Camion> findAll() {
        return datastore.find(Camion.class).iterator().toList();
    }

    @Override
    public List<Camion> findDisponibles() {
        return findByEstado(EstadoCamion.DISPONIBLE);
    }

    @Override
    public List<Camion> findByEstado(EstadoCamion estado) {
        return datastore.find(Camion.class).filter(Filters.eq("estado", estado)).iterator().toList();
    }

    @Override
    public Optional<Camion> findByPatente(String patente) {
        return Optional.ofNullable(datastore.find(Camion.class).filter(Filters.eq("patente", patente)).first());
    }
}