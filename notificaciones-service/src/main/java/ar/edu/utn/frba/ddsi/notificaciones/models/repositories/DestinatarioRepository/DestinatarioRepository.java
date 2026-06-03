package ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;
import java.util.List;
import java.util.Optional;

public interface DestinatarioRepository {
  void save(Destinatario destinatario);
  Optional<Destinatario> findById(Long id);
  List<Destinatario> findAll();
}
