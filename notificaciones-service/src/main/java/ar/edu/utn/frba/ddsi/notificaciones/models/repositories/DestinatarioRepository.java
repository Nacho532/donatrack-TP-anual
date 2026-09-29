package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DestinatarioRepository extends JpaRepository<Destinatario, Long> {

  /** Todos los contactos (activos o no) de un destinatario. */
  List<Destinatario> findByTipoAndIdExterno(TipoDestinatario tipo, Long idExterno);

  /** Los contactos a los que hay que notificar hoy. */
  List<Destinatario> findByTipoAndIdExternoAndActivoTrue(TipoDestinatario tipo, Long idExterno);

  /** Por ejemplo, todas las personas administradoras. */
  List<Destinatario> findByTipoAndActivoTrue(TipoDestinatario tipo);
}
