package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;

/**
 * Pedido de notificación.
 *
 * <p>A quién: {@code tipoDestinatario} + {@code idDestinatario} (el id que le da donaciones).
 * Para ADMINISTRADOR se puede omitir el id y se notifica a todas las personas administradoras.</p>
 *
 * <p>Compatibilidad: incentivos-service todavía manda {@code destinatarioId} (id de donante). Si
 * llega solo ese campo, se interpreta como DONANTE. Los campos extra que mande (contacto, medio)
 * se ignoran: el contacto sale de lo registrado en este servicio.</p>
 *
 * <p>Las validaciones están en el constructor: un JSON inválido se rechaza con 400 antes de
 * llegar al servicio.</p>
 */
public record NotificacionRequest(
    TipoDestinatario tipoDestinatario,
    Long idDestinatario,
    Long destinatarioId, // obsoleto: solo para compatibilidad con incentivos-service
    String asunto,
    String texto
) {

  public NotificacionRequest {
    if (tipoDestinatario == null && idDestinatario == null && destinatarioId != null) {
      tipoDestinatario = TipoDestinatario.DONANTE;
      idDestinatario = destinatarioId;
    }
    if (tipoDestinatario == null) {
      throw new DatoInvalidoException(
          "tipoDestinatario es obligatorio (DONANTE, ENTIDAD_BENEFICIARIA o ADMINISTRADOR).");
    }
    if (idDestinatario == null && tipoDestinatario != TipoDestinatario.ADMINISTRADOR) {
      throw new DatoInvalidoException("idDestinatario es obligatorio para " + tipoDestinatario + ".");
    }
    if (texto == null || texto.isBlank()) {
      throw new DatoInvalidoException("El texto del mensaje no puede estar vacío.");
    }
  }

  public static NotificacionRequest para(TipoDestinatario tipo, Long id, String asunto, String texto) {
    return new NotificacionRequest(tipo, id, null, asunto, texto);
  }

  public boolean esParaTodosLosAdministradores() {
    return tipoDestinatario == TipoDestinatario.ADMINISTRADOR && idDestinatario == null;
  }
}
