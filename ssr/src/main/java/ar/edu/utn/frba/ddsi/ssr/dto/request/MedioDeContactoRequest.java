package ar.edu.utn.frba.ddsi.ssr.dto.request;

/** Medio de contacto tal como lo recibe donaciones-service. medio: EMAIL, TELEFONO o WHATSAPP. */
public record MedioDeContactoRequest(String medio, String contacto) {
}
