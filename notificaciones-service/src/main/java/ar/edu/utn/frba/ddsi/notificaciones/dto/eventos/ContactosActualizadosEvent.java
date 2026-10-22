package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

import ar.edu.utn.frba.ddsi.notificaciones.dto.ContactoDto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;

import java.util.List;

/**
 * Evento que publica donaciones-service cuando se registran o cambian los contactos de un
 * destinatario. Reemplaza al PUT /destinatarios/{tipo}/{idExterno}: lleva los mismos datos.
 *
 * <p>Reutiliza {@link ContactoDto}, así un contacto sin medio o vacío se rechaza igual que por HTTP.</p>
 */
public record ContactosActualizadosEvent(
        TipoDestinatario tipo,
        Long idExterno,
        List<ContactoDto> contactos
) {}
