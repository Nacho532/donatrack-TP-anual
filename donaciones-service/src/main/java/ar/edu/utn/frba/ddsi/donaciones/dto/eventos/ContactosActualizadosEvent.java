package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

import java.util.List;

/**
 * Evento que donaciones publica en RabbitMQ cuando se registran o cambian los contactos de un
 * destinatario (donante, entidad beneficiaria o persona administradora).
 * Notificaciones lo consume y reemplaza la copia de contactos que usa para enviar avisos.
 *
 * @param tipo       DONANTE, ENTIDAD_BENEFICIARIA o ADMINISTRADOR
 * @param idExterno  id del destinatario en donaciones
 * @param contactos  contactos vigentes (reemplazan a los anteriores)
 */
public record ContactosActualizadosEvent(
        String tipo,
        Long idExterno,
        List<Contacto> contactos
) {
    public record Contacto(TipoMedioDeContacto medio, String contacto) {}
}
