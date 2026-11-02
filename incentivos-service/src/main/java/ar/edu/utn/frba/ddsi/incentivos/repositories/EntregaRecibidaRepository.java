package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.EntregaRecibida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface EntregaRecibidaRepository extends JpaRepository<EntregaRecibida, Long> {

    List<EntregaRecibida> findByDonanteId(Long donanteId);

    List<EntregaRecibida> findByDonanteIdAndFechaAfter(Long donanteId, LocalDateTime desde);

    List<EntregaRecibida> findByFechaGreaterThanEqual(LocalDateTime desde);

    @Query("select count(distinct e.entidadBeneficiariaId) from EntregaRecibida e")
    long cantidadDeOrganizacionesAyudadas();
}
