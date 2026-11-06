package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.EntregaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.Query;
import dev.morphia.query.Sort;
import dev.morphia.query.filters.Filters;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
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

    @Override
    public List<Entrega> findByEntidad(Long entidadId, EstadoEntrega estado) {
        Query<Entrega> query = datastore.find(Entrega.class)
                .filter(Filters.eq("entidadBeneficiariaId", entidadId));
        if (estado != null) {
            query.filter(Filters.eq("estado", estado));
        }
        return query.iterator().toList();
    }

    @Override
    public List<Entrega> findByDonacion(Long donacionId) {
        return datastore.find(Entrega.class)
                .filter(Filters.eq("donacion.donacionId", donacionId))
                .iterator().toList();
    }

    @Override
    public List<Entrega> findFiltradas(EstadoEntrega estado, Boolean conFotos, LocalDateTime desde, Integer limite) {
        Query<Entrega> query = datastore.find(Entrega.class);
        if (estado != null) {
            query.filter(Filters.eq("estado", estado));
        }
        if (conFotos != null) {
            query.filter(conFotos
                    ? Filters.exists("fotosRecepcion.0")
                    : Filters.size("fotosRecepcion", 0));
        }
        if (desde != null) {
            query.filter(Filters.gte("fechaEntrega", desde));
        }
        FindOptions opciones = new FindOptions().sort(Sort.descending("fechaEntrega"));
        if (limite != null && limite > 0) {
            opciones.limit(limite);
        }
        return query.iterator(opciones).toList();
    }

    @Override
    public List<Entrega> findByDonante(Long donanteId, EstadoEntrega estado) {
        Query<Entrega> query = datastore.find(Entrega.class)
                .filter(Filters.eq("donanteId", donanteId));
        if (estado != null) {
            query.filter(Filters.eq("estado", estado));
        }
        return query.iterator().toList();
    }
}