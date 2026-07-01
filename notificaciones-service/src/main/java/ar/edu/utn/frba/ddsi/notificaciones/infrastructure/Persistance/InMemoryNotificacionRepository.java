package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.Persistance;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository.NotificacionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryNotificacionRepository implements NotificacionRepository {

  private final Map<String, Notificacion> almacen = new ConcurrentHashMap<>();

  @Override
  public void save(Notificacion notificacion) {
    almacen.put(notificacion.getId(), notificacion);
  }

  @Override
  public Optional<Notificacion> findById(String id) {
    return Optional.ofNullable(almacen.get(id));
  }

  @Override
  public List<Notificacion> findAll() {
    return new ArrayList<>(almacen.values());
  }

  @Override
  public List<Notificacion> findByDestinatarioId(Long destinatarioId) {
    return almacen.values().stream()
        .filter(n -> n.getDestinatario().getId().equals(destinatarioId))
        .toList();
  }
}