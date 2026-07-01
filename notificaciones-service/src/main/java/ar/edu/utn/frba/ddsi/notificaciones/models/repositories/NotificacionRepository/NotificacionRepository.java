package ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import java.util.List;
import java.util.Optional;

public interface NotificacionRepository {
  void save(Notificacion notificacion);
  Optional<Notificacion> findById(String id);
  List<Notificacion> findAll();
  List<Notificacion> findByDestinatarioId(Long destinatarioId);
}