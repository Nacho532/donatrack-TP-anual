package ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, String> {
  List<Notificacion> findByDestinatarioId(Long destinatarioId);
}