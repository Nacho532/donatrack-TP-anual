package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
    Optional<DonacionIndependiente> findById(Long id);
    DonacionIndependiente save(DonacionIndependiente donacionIndependiente);
    void delete(DonacionIndependiente donacionIndependiente);
    List<DonacionIndependiente> findAll();
}