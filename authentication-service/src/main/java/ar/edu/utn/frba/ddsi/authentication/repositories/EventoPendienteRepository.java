package ar.edu.utn.frba.ddsi.authentication.repositories;

import ar.edu.utn.frba.ddsi.authentication.models.entities.EventoPendiente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoPendienteRepository extends JpaRepository<EventoPendiente, Long> {

    /** Los que todavía no salieron, en el orden en que se crearon. */
    List<EventoPendiente> findTop50ByEnviadoIsNullOrderByIdAsc();
}
