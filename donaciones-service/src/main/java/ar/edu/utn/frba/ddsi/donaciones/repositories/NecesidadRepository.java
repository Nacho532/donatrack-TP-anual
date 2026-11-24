package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;


@Repository
public interface NecesidadRepository extends JpaRepository<Necesidad, Long> {

    List<Necesidad> findByEntidadId(Long entidadId);

    List<Necesidad> findBySubcategoriaNombre(String nombreSubcategoria);

    List<Necesidad> findBySubcategoriaId(Long subcategoriaId);

    /** Cuántas necesidades en esos estados tiene cada entidad: filas [entidadId, cantidad] (una sola consulta). */
    @Query("select n.entidad.id, count(n) from Necesidad n where n.estado in :estados group by n.entidad.id")
    List<Object[]> contarPorEntidad(@Param("estados") Collection<EstadoNecesidad> estados);

    /** Recurrentes con periodicidad cuyo período terminó antes de {@code ahora}: les toca reiniciar el cupo. */
    @Query("""
            select n from Necesidad n
            where n.tipo = ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad.RECURRENTE
              and n.periodicidad is not null
              and n.fechaVencimiento <= :ahora
            """)
    List<Necesidad> findRecurrentesConPeriodoTerminado(@Param("ahora") java.time.LocalDateTime ahora);
}
