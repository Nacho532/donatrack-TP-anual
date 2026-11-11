package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionDetalleResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionRequest;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.util.List;

public interface NotificacionService {

  /** Crea e intenta enviar una notificación por cada contacto activo del destinatario. */
  List<NotificacionResponse> notificar(NotificacionRequest request);

  /** Nuevo intento de una notificación en REINTENTANDO. Si ya no lo está, no hace nada. */
  void reintentar(String notificacionId);

  List<NotificacionResponse> listarPorDestinatario(TipoDestinatario tipo, Long idExterno);

  NotificacionDetalleResponse obtener(String notificacionId);

  /** Bandeja de un destinatario (P17): asunto, texto, medio, estado y fecha, de la más reciente a la más vieja. */
  List<ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionBandejaResponse> bandeja(TipoDestinatario tipo, Long idExterno);
}
