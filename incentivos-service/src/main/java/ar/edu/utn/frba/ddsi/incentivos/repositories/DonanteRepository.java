package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DonanteRepository extends JpaRepository<Donante, UUID> {
}