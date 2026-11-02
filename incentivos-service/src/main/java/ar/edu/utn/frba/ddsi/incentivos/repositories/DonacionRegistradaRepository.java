package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface DonacionRegistradaRepository extends JpaRepository<DonacionRegistrada, Long> {

    List<DonacionRegistrada> findByDonanteId(Long donanteId);

    List<DonacionRegistrada> findByDonanteIdAndFechaAfter(Long donanteId, LocalDateTime desde);

    List<DonacionRegistrada> findByFechaGreaterThanEqual(LocalDateTime desde);

    @Query("select coalesce(sum(d.cantidadBienes), 0L) from DonacionRegistrada d")
    long totalDeBienes();
}
