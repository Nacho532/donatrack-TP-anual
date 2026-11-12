package ar.edu.utn.frba.ddsi.notificaciones.dto.eventos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

/**
 * Lo publica authentication-service al crear la cuenta de un donante importado por CSV (auth.usuario.creado) o una
 * cuenta interna desde P35 (auth.cuenta-interna.creada, con rol ADMIN o CHOFER y sin donanteId).
 * Trae la contraseña temporal para enviársela por email; no se guarda en ningún lado.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioCreadoEvent(UUID usuarioId, Long donanteId, String email, String passwordTemporal,
                                 UUID importacionId, String rol) {

  /** Cuenta de administración o de chofer (no de donante). */
  public boolean esCuentaInterna() {
    return rol != null && !"DONANTE".equals(rol);
  }
}
