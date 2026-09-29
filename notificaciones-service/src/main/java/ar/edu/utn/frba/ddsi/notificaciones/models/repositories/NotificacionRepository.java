package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, String> {

  /** Trae el destinatario en la misma consulta (la relación es LAZY y open-in-view está apagado). */
  @Query("""
      select n from Notificacion n join fetch n.destinatario d
      where d.tipo = :tipo and d.idExterno = :idExterno
      order by n.fechaCreacion desc
      """)
  List<Notificacion> buscarPorDestinatario(@Param("tipo") TipoDestinatario tipo,
                                           @Param("idExterno") Long idExterno);

  @Query("select n from Notificacion n join fetch n.destinatario where n.id = :id")
  Optional<Notificacion> buscarConDestinatario(@Param("id") String id);
}
