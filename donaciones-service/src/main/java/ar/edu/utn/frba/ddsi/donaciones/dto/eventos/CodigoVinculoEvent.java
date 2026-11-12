package ar.edu.utn.frba.ddsi.donaciones.dto.eventos;

/**
 * donaciones.vinculo.codigo: notificaciones envía el código por email (siempre al email del perfil, no al medio
 * preferido: lo que se verifica es justamente ese email). Viaja en claro una vez; acá solo queda el hash.
 */
public record CodigoVinculoEvent(String email, String nombre, String codigo, int minutosVigencia) {}
