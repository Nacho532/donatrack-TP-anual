package ar.edu.utn.frba.ddsi.incentivos.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingMensual;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RankingMensualRepository extends JpaRepository<RankingMensual, Long> {

    Optional<RankingMensual> findByAnioAndMes(int anio, int mes);

    boolean existsByAnioAndMes(int anio, int mes);

    List<RankingMensual> findAllByOrderByAnioDescMesDesc();

    /** El último mes cerrado que tiene ranking. */
    Optional<RankingMensual> findFirstByOrderByAnioDescMesDesc();
}
