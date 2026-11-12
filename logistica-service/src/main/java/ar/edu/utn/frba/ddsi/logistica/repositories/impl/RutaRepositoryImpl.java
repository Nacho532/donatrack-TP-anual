package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.RutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RutaRepositoryImpl implements RutaRepository {
    private final Datastore datastore;

    public RutaRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public Ruta save(Ruta ruta) {

        if (ruta.getEntregas() != null) {
            for (Entrega entrega : ruta.getEntregas()) {
                datastore.save(entrega);
            }
        }

        datastore.save(ruta);
        return ruta;
    }

    @Override
    public List<Ruta> findAll() {
        return datastore.find(Ruta.class).iterator().toList();
    }

    @Override
    public Optional<Ruta> findById(ObjectId id) {
        return Optional.ofNullable(datastore.find(Ruta.class).filter(Filters.eq("_id", id)).first());
    }

    @Override
    public List<Ruta> findByEstado(EstadoRuta estado) {
        return datastore.find(Ruta.class)
                .filter(Filters.eq("estado", estado))
                .iterator().toList();
    }

    @Override
    public List<Ruta> findIniciadasConEntregas(List<Entrega> entregas) {
        return datastore.find(Ruta.class)
                .filter(Filters.eq("estado", EstadoRuta.INICIADA),
                        Filters.in("entregas", entregas))
                .iterator().toList();
    }

    @Override
    public boolean existeConCamion(Camion camion) {
        return datastore.find(Ruta.class)
                .filter(Filters.eq("camion", camion))
                .first() != null;
    }

    @Override
    public boolean existeConCamionEnEstado(Camion camion, EstadoRuta estado) {
        return datastore.find(Ruta.class)
                .filter(Filters.eq("camion", camion), Filters.eq("estado", estado))
                .first() != null;
    }

    @Override
    public List<Ruta> findByChoferId(String choferId) {
        return datastore.find(Ruta.class)
                .filter(Filters.eq("choferId", choferId))
                .iterator().toList();
    }
}
