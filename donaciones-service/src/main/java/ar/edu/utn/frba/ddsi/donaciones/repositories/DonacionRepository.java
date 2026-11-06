package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonacionRepository extends JpaRepository<DonacionIndependiente, Long>, JpaSpecificationExecutor<DonacionIndependiente> {

    List<DonacionIndependiente> findByEstado(EstadoDonacion estado);

    /**
     * La donación con la fila bloqueada hasta el fin de la transacción (SELECT ... FOR UPDATE). La usan los eventos
     * de logística: el inicio de ruta y la entrega llegan por colas distintas y pueden procesarse a la vez; así el
     * segundo espera y ve el estado que dejó el primero.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DonacionIndependiente d where d.id = :id")
    Optional<DonacionIndependiente> findParaActualizar(@Param("id") Long id);

    @Query("""
            select count(d) from DonacionIndependiente d
            where d.estado = :estado
              and d.necesidadConfirmada.entidad.id = :entidadId
              and d.fechaAsignacion > :desde
            """)
    long countByEstadoYEntidadDesde(@Param("estado") EstadoDonacion estado,
                                    @Param("entidadId") Long entidadId,
                                    @Param("desde") LocalDateTime desde);

    /** Donaciones asignadas a la entidad (vía su necesidad confirmada) desde la fecha dada. */
    default long countDonacionesEntregadasAEntidadDesde(Long entidadId, LocalDateTime haceUnTrimestre) {
        return countByEstadoYEntidadDesde(EstadoDonacion.ASIGNADA, entidadId, haceUnTrimestre);
    }

    List<DonacionIndependiente> findByEstadoIn(Collection<EstadoDonacion> estados);

    /** True si alguna donación quedó asignada a una necesidad de la entidad (impide darla de baja). */
    boolean existsByNecesidadConfirmada_Entidad_Id(Long entidadId);

    /** True si alguna donación quedó asignada a la necesidad (impide eliminarla). */
    boolean existsByNecesidadConfirmada_Id(Long necesidadId);
}
