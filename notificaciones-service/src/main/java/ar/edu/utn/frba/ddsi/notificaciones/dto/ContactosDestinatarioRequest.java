package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import java.util.List;

/** Lista completa de contactos de un destinatario: reemplaza a la anterior (PUT idempotente). */
public record ContactosDestinatarioRequest(List<ContactoDto> contactos) {

  public ContactosDestinatarioRequest {
    if (contactos == null || contactos.isEmpty()) {
      throw new DatoInvalidoException("Hay que informar al menos un contacto.");
    }
    contactos = List.copyOf(contactos);
  }
}
