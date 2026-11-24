package ar.edu.utn.frba.ddsi.donaciones.repositories;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonanteRepository extends JpaRepository<PersonaDonante, Long> {

    /** Busca por el contacto del medio predeterminado (columna desnormalizada medio_predet_valor). */
    @Query("select d from PersonaDonante d where lower(d.medioPredeterminado.contacto) = lower(:email)")
    Optional<PersonaDonante> findByEmail(@Param("email") String email);

    /**
     * Trae también los medios de contacto: la importación masiva corre en segundo plano y sin transacción, y les
     * agrega el email y el teléfono a los donantes que ya existían. Sin esto, la lista es lazy y falla con
     * "Cannot lazily initialize collection ... mediosDeContacto" (todas las filas de donantes existentes se omitían).
     */
    @EntityGraph(attributePaths = "mediosDeContacto")
    @Query("""
            select d from PersonaDonante d
            where d.tipoPersona = :tipoPersona
              and d.tipoDocumento = :tipoDocumento
              and d.documento = :documento
            """)
    Optional<PersonaDonante> findByIdentificacion(@Param("tipoPersona") TipoPersona tipoPersona,
                                                  @Param("tipoDocumento") TipoDocumento tipoDocumento,
                                                  @Param("documento") String documento);

    @Query("select d from PersonaDonante d where d.ultimaActividad is null or d.ultimaActividad < :fechaLimite")
    List<PersonaDonante> findByUltimaActividadAnteriorA(@Param("fechaLimite") LocalDateTime fechaLimite);

    default List<PersonaDonante> findInactivos(int dias) {
        return findByUltimaActividadAnteriorA(LocalDateTime.now().minusDays(dias));
    }

    List<PersonaDonante> findByUltimaActividadGreaterThanEqualAndUltimaActividadLessThan(LocalDateTime desde, LocalDateTime hasta);

    /** Los que pasaron a estar inactivos en el último día: su última actividad fue hace entre {@code dias} y {@code dias}+1 días. */
    default List<PersonaDonante> findQueCumplieronInactividad(int dias) {
        LocalDateTime limite = LocalDateTime.now().minusDays(dias);
        return findByUltimaActividadGreaterThanEqualAndUltimaActividadLessThan(limite.minusDays(1), limite);
    }
    List<PersonaDonante> findByDocumento(String documento);

    /** Perfil vinculado a una cuenta de authentication-service (registro idempotente). */
    Optional<PersonaDonante> findByUsuarioId(UUID usuarioId);

    @Query("""
        select distinct d from PersonaDonante d
        join d.mediosDeContacto m
        where m.medio = :tipo and lower(m.contacto) = lower(:contacto)
        """)
    List<PersonaDonante> findByContacto(@Param("tipo") TipoMedioDeContacto tipo,
                                        @Param("contacto") String contacto);
}
