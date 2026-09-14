package ar.edu.utn.frba.ddsi.incentivos.repositories;


import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DonacionRepository extends JpaRepository<Donacion, UUID> {
    List<Donacion> findByDonanteId(UUID donanteId);

}
