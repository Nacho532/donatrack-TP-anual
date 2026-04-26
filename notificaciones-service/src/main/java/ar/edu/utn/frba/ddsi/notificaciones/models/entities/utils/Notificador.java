package ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils;

import ar.edu.utn.frba.ddsi.common.domain.Contactable;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;

public interface Notificador {
  void enviar(Mensaje mensaje, Contactable destinatario);
}
