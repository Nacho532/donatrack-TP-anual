package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InsigniaRepository extends JpaRepository<Insignia, UUID> {
}