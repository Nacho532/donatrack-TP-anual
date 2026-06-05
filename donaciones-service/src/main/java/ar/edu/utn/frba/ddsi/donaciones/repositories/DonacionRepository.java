package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DonacionRepository {
    Optional<DonacionIndependiente> findById(Long id);
    DonacionIndependiente save(DonacionIndependiente donacionIndependiente);
    void delete(DonacionIndependiente donacionIndependiente);
    List<DonacionIndependiente> findAll();


    List<DonacionIndependiente> findByEstado(EstadoDonacion estado);

    long countDonacionesEntregadasAEntidadDesde(Long entidadId, LocalDateTime haceUnTrimestre);
}