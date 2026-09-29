package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import java.util.List;

public record DestinatarioResponse(
    TipoDestinatario tipo,
    Long idExterno,
    List<ContactoDto> contactos
) {}
