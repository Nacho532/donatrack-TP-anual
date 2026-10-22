package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.eventos.UsuarioCreadoEvent;

/** Envía por email el usuario y la contraseña temporal a los donantes importados por CSV. */
public interface EnvioCredencialesService {

  void enviar(UsuarioCreadoEvent evento);
}
