package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

import java.util.UUID;

/**
 * Donante importado por CSV que todavía no tiene cuenta. Lo consume authentication-service para
 * crearle el usuario (rol DONANTE) y enviarle sus credenciales.
 *
 * @param donanteId id del donante en donaciones
 * @param email         email del CSV: será el usuario de inicio de sesión
 * @param importacionId identifica el archivo importado (todas sus filas comparten el mismo); permite,
 *                      por ejemplo, que notificaciones limite cuántas credenciales envía por archivo
 */
public record DonanteImportadoEvent(Long donanteId, String email, UUID importacionId) {}
