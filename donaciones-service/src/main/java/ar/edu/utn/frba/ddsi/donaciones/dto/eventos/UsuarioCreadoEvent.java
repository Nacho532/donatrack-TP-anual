package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/**
 * Lo publica authentication-service cuando crea la cuenta de un donante importado.
 * Donaciones guarda el usuarioId en el perfil para vincularlo con la cuenta.
 * (El evento también trae la contraseña temporal para notificaciones; acá se ignora.)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioCreadoEvent(UUID usuarioId, Long donanteId, String email) {}
