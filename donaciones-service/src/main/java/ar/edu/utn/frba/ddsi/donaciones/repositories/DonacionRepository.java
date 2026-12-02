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
import java.util.Set;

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
            where d.estado in :estados
              and d.necesidadConfirmada.entidad.id = :entidadId
              and d.fechaAsignacion > :desde
            """)
    long countByEstadosYEntidadDesde(@Param("estados") Collection<EstadoDonacion> estados,
                                     @Param("entidadId") Long entidadId,
                                     @Param("desde") LocalDateTime desde);

    /**
     * Estados de una donación que la entidad ya tiene (asignada) o recibió. Si solo se contara ASIGNADA, una donación
     * dejaría de sumar al pasar a LISTA_PARA_ENTREGAR / EN_TRASLADO / ENTREGADA, y una entidad muy atendida
     * parecería sub-atendida. ENTREGA_FALLIDA no cuenta: la entidad no la recibió.
     */
    Set<EstadoDonacion> ESTADOS_RECIBIDA_O_EN_CAMINO = Set.of(
            EstadoDonacion.ASIGNADA,
            EstadoDonacion.LISTA_PARA_ENTREGAR,
            EstadoDonacion.EN_TRASLADO,
            EstadoDonacion.ENTREGADA
    );

    /** Donaciones asignadas a la entidad (vía su necesidad confirmada) desde la fecha dada, en camino o entregadas. */
    default long countDonacionesEntregadasAEntidadDesde(Long entidadId, LocalDateTime haceUnTrimestre) {
        return countByEstadosYEntidadDesde(ESTADOS_RECIBIDA_O_EN_CAMINO, entidadId, haceUnTrimestre);
    }

    List<DonacionIndependiente> findByEstadoIn(Collection<EstadoDonacion> estados);

    /** True si alguna donación quedó asignada a una necesidad de la entidad (impide darla de baja). */
    boolean existsByNecesidadConfirmada_Entidad_Id(Long entidadId);

    /** True si alguna donación quedó asignada a la necesidad (impide eliminarla). */
    boolean existsByNecesidadConfirmada_Id(Long necesidadId);
}
