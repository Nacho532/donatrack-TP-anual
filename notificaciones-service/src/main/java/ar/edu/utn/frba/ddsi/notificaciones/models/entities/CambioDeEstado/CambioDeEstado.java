package ar.edu.utn.frba.ddsi.notificaciones.models.entities.CambioDeEstado;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.EstadoDeNotificacion;
import java.time.LocalDateTime;

public class CambioDeEstado {

  private final EstadoDeNotificacion estadoAnterior;
  private final EstadoDeNotificacion estadoNuevo;
  private final LocalDateTime fechaCambio;
  private final String motivo;

  // ── Constructor ────────────────────────────────────────────

  public CambioDeEstado(EstadoDeNotificacion estadoAnterior,
                        EstadoDeNotificacion estadoNuevo,
                        String motivo) {
    this.estadoAnterior = estadoAnterior;
    this.estadoNuevo = estadoNuevo;
    this.fechaCambio = LocalDateTime.now();
    this.motivo = motivo;
  }
}
