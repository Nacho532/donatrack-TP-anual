package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/** Respuesta de POST /auth/registro: solo interesa el id para vincular el perfil. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioCreado(UUID id) {
}
