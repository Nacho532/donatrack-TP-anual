package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.Persistance;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository.DestinatarioRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryDestinatarioRepository implements DestinatarioRepository {

  private final Map<Long, Destinatario> almacen = new ConcurrentHashMap<>();

  @Override
  public void save(Destinatario destinatario) {
    almacen.put(destinatario.getId(), destinatario);
  }

  @Override
  public Optional<Destinatario> findById(Long id) {
    return Optional.ofNullable(almacen.get(id));
  }

  @Override
  public List<Destinatario> findAll() {
    return new ArrayList<>(almacen.values());
  }
}