package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    Optional<Donacion> findById(Long id);
    Donacion save(Donacion donacion);
    void delete(Donacion donacion);
    List<Donacion> findAll();
}