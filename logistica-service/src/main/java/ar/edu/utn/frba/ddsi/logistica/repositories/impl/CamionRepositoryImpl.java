package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.UpdateOptions;
import dev.morphia.query.filters.Filters;
import dev.morphia.query.updates.UpdateOperators;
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

    @Override
    public void actualizarEstado(ObjectId id, EstadoCamion estado) {
        datastore.find(Camion.class)
                .filter(Filters.eq("_id", id))
                .update(new UpdateOptions(), UpdateOperators.set("estado", estado));
    }

    @Override
    public void actualizarUbicacion(ObjectId id, UbicacionCamion ubicacion) {
        datastore.find(Camion.class)
                .filter(Filters.eq("_id", id))
                .update(new UpdateOptions(), UpdateOperators.set("ubicacionActual", ubicacion));
    }

    @Override
    public void actualizarDatos(ObjectId id, String patente, double capacidadVolumen, double altura, double capacidadCarga) {
        datastore.find(Camion.class)
                .filter(Filters.eq("_id", id))
                .update(new UpdateOptions(),
                        UpdateOperators.set("patente", patente),
                        UpdateOperators.set("capacidadVolumen", capacidadVolumen),
                        UpdateOperators.set("altura", altura),
                        UpdateOperators.set("capacidadCarga", capacidadCarga));
    }
}