package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;

import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class DonacionRepositoryInMemory implements DonacionRepository {
    private Map<Long, Donacion> donaciones = new HashMap<>();

    @Override
    public Optional<Donacion> buscarPorId(long id) {
        return Optional.ofNullable(donaciones.get(id));
    }

    @Override
    public void guardar(Donacion donacion) {
        donaciones.put(donacion.getId(), donacion);
    }
}
