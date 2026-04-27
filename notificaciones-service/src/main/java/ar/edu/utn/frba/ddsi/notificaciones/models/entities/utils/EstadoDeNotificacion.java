package ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils;

public enum EstadoDeNotificacion {

  /** La notificación fue creada pero aún no se intentó enviar. */
  PENDIENTE,

  /** El envío está en curso. */
  EN_PROCESO,

  /** La notificación fue enviada exitosamente al destinatario. */
  ENVIADA,

  /** El envío falló y se programó un reintento. */
  REINTENTANDO,

  /** Se agotaron los reintentos o se produjo un error irrecuperable. */
  FALLIDA;

  public boolean esEstadoFinal() {
    return this == ENVIADA || this == FALLIDA;
  }
}

