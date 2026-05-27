package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.factory;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.Notificador;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class NotificadorFactory {

  private final List<Notificador> notificadores;

  public NotificadorFactory(List<Notificador> notificadores) {
    this.notificadores = notificadores;
  }

  public Notificador obtenerNotificador(TipoMedioDeContacto tipo) {
    return notificadores.stream()
        .filter(n -> n.getTipo() == tipo)
        .findFirst()
        .orElseThrow(() -> new DatoInvalidoException(
            "No existe notificador para el medio: " + tipo));
  }
}