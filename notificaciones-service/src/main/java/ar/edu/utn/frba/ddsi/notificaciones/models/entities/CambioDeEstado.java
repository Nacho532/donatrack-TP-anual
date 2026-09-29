package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.TransicionInvalidaException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.EstadoDeNotificacion;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CambioDeEstado {

  public static final int MAX_MOTIVO = 1000;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado_anterior", length = 20)
  private EstadoDeNotificacion estadoAnterior;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado_nuevo", length = 20)
  private EstadoDeNotificacion estadoNuevo;

  @Column(name = "fecha_cambio")
  private LocalDateTime fechaCambio;

  /** Los rebotes reales de SMTP/Twilio superan fácilmente los 255 caracteres. */
  @Column(name = "motivo", length = MAX_MOTIVO)
  private String motivo;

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
    this.motivo = recortar(motivo);
  }

  /** Nunca dejamos que un motivo largo impida guardar la notificación. */
  private static String recortar(String motivo) {
    if (motivo == null || motivo.length() <= MAX_MOTIVO) {
      return motivo;
    }
    return motivo.substring(0, MAX_MOTIVO - 3) + "...";
  }
}