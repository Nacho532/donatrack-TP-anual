package ar.edu.utn.frba.ddsi.incentivos.repositories.impl;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;

import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class DonacionRepositoryInMemory implements DonacionRepository {
    private Map<Long, Donacion> donaciones = new HashMap<>();

    @Override
    public Optional<Donacion> buscarPorId(long id) {
        return Optional.ofNullable(donaciones.get(id));
    }

    @Override
    public List<Donacion> obtenerDonacionesDonante(long idDonante) {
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
