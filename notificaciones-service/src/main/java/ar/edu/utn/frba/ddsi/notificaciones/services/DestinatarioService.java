package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.ContactoDto;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioResponse;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.util.List;

public interface DestinatarioService {

  /** Deja como contactos activos exactamente los informados (idempotente). */
  DestinatarioResponse reemplazarContactos(TipoDestinatario tipo, Long idExterno, List<ContactoDto> contactos);

  DestinatarioResponse obtener(TipoDestinatario tipo, Long idExterno);
}
