package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DonacionPendienteRepositoryImpl implements DonacionPendienteRepository {
    private final Datastore datastore;

    public DonacionPendienteRepositoryImpl(Datastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public DonacionAEntregar guardar(DonacionAEntregar donacion) {
        datastore.save(donacion);
        return donacion;
    }

    @Override
    public List<DonacionAEntregar> obtenerTodas() {
        return datastore.find(DonacionAEntregar.class).iterator().toList();
    }

    @Override
    public List<DonacionAEntregar> obtenerPendientesParaPlanificar() {
        return findByRequiereRevisionManual(false);
    }

    @Override
    public List<DonacionAEntregar> findByRequiereRevisionManual(boolean requiereRevisionManual) {
        return datastore.find(DonacionAEntregar.class)
                .filter(Filters.eq("requiereRevisionManual", requiereRevisionManual))
                .iterator().toList();
    }

    @Override
    public Optional<DonacionAEntregar> findByDonacionId(Long donacionId) {
        return Optional.ofNullable(datastore.find(DonacionAEntregar.class)
                .filter(Filters.eq("donacionId", donacionId))
                .first());
    }

    @Override
    public void eliminar(Long donacionId) {
        datastore.find(DonacionAEntregar.class).filter(Filters.eq("donacionId", donacionId)).delete();
    }

    @Override
    public List<DonacionAEntregar> findByEntidad(Long entidadId) {
        return datastore.find(DonacionAEntregar.class)
                .filter(Filters.eq("entidadBeneficiariaId", entidadId))
                .iterator().toList();
    }
}
