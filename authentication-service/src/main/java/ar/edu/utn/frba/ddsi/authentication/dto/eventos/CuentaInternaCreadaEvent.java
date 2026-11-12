package ar.edu.utn.frba.ddsi.authentication.dto.eventos;

import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

import java.util.UUID;

/**
 * Cuenta ADMIN o CHOFER creada por una persona administradora (routing key auth.cuenta-interna.creada).
 * Notificaciones envía las credenciales con la misma plantilla que a los donantes importados: por eso los
 * nombres de usuarioId, email y passwordTemporal coinciden con UsuarioCreadoEvent. Donaciones, si el rol es
 * ADMIN, vincula (o crea) la PersonaAdministradora con este usuarioId.
 */
public record CuentaInternaCreadaEvent(UUID usuarioId, String email, String passwordTemporal, Rol rol, String nombre) {}
