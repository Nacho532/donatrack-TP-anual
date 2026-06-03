package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

public record DestinatarioResponse(
    Long id,
    TipoMedioDeContacto medio,
    String contacto
) {}