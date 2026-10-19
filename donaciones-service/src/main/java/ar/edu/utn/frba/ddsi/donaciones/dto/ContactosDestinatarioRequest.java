package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import java.util.List;

/** Cuerpo de PUT /destinatarios/{tipo}/{id} en notificaciones-service. */
public record ContactosDestinatarioRequest(List<Contacto> contactos) {

    public record Contacto(TipoMedioDeContacto medio, String contacto) {}
}
