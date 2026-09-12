package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;

import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class DonacionRepositoryInMemory implements DonacionRepository {
    private Map<UUID, Donacion> donaciones = new HashMap<>();

    @Override
    public Optional<Donacion> buscarPorId(UUID id) {
        return Optional.ofNullable(donaciones.get(id));
    }

    @Override
    public List<Donacion> obtenerDonacionesDonante(UUID idDonante) {
        return donaciones.values()
                .stream()
                .filter(d-> d.getDonanteId().equals(idDonante))
                .toList();
    }

    @Override
    public void guardar(Donacion donacion) {
        donaciones.put(donacion.getId(), donacion);
    }
}
