package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface InsigniaRepository extends JpaRepository<Insignia, Long> {

    /** Insignias obtenidas en [desde, hasta), con su donante (para el ranking). */
    @Query("select i from Insignia i join fetch i.donante where i.obtenidaEn >= :desde and i.obtenidaEn < :hasta")
    List<Insignia> obtenidasEntre(LocalDateTime desde, LocalDateTime hasta);

    List<Insignia> findByObtenidaEnGreaterThanEqual(LocalDateTime desde);
}
