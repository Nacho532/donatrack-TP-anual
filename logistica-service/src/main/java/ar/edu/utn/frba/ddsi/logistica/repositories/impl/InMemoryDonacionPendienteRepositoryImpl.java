package ar.edu.utn.frba.ddsi.logistica.repositories.impl;

import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.repositories.DonacionPendienteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryDonacionPendienteRepositoryImpl implements DonacionPendienteRepository {

    private final List<DonacionAEntregar> pendientes = new ArrayList<>();

    @Override
    public DonacionAEntregar guardar(DonacionAEntregar donacionAEntregar) {
        eliminar(donacionAEntregar.getDonacionId());
        pendientes.add(donacionAEntregar);
        return donacionAEntregar;
    }

    @Override
    public List<DonacionAEntregar> obtenerPendientes() {
        return new ArrayList<>(pendientes);
    }

    @Override
    public Optional<DonacionAEntregar> findByDonacionId(Long donacionId) {
        return pendientes.stream()
                .filter(d -> d.getDonacionId().equals(donacionId))
                .findFirst();
    }

    @Override
    public void eliminar(Long donacionId) {
        pendientes.removeIf(d -> d.getDonacionId().equals(donacionId));
    }
}
