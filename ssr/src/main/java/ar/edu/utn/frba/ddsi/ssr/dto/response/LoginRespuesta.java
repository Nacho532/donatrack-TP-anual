package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/** Respuesta de POST /auth/login del Servicio de Autenticación. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LoginRespuesta(String token, UUID id, String rol) {
}
