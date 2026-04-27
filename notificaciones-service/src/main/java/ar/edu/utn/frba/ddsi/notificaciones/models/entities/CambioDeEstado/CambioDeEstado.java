package ar.edu.utn.frba.ddsi.notificaciones.models.entities.CambioDeEstado;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.datoInvalidoException.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.transicionInvalida.TransicionInvalidaException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.EstadoDeNotificacion;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class CambioDeEstado {

  private final EstadoDeNotificacion estadoAnterior;
  private final EstadoDeNotificacion estadoNuevo;
  private final LocalDateTime fechaCambio;
  private final String motivo;

  public CambioDeEstado(EstadoDeNotificacion estadoAnterior,
                        EstadoDeNotificacion estadoNuevo,
                        String motivo) {
    if (estadoAnterior == null || estadoNuevo == null) {
      throw new DatoInvalidoException("Los estados anterior y nuevo no pueden ser nulos.");
    }
    if (estadoAnterior == estadoNuevo) {
      throw new TransicionInvalidaException(
          "El estado nuevo debe ser distinto al anterior. Estado recibido: " + estadoAnterior
      );
    }

    this.estadoAnterior = estadoAnterior;
    this.estadoNuevo = estadoNuevo;
    this.fechaCambio = LocalDateTime.now();
    this.motivo = motivo;
  }
}
