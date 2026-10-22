package ar.edu.utn.frba.ddsi.authentication.dto.eventos;

import java.util.UUID;

/**
 * Cuenta creada para un donante importado. Donaciones guarda el usuarioId en el perfil y
 * notificaciones le envía las credenciales por email (por eso viaja la contraseña temporal en claro).
 * importacionId viene del evento de donaciones y se reenvía tal cual.
 */
public record UsuarioCreadoEvent(UUID usuarioId, Long donanteId, String email, String passwordTemporal,
                                 UUID importacionId) {}
