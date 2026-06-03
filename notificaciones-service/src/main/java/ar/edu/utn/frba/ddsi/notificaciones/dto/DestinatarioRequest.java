package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;

public record DestinatarioRequest(
    Long id,
    String contacto,
    TipoMedioDeContacto medio
) {}