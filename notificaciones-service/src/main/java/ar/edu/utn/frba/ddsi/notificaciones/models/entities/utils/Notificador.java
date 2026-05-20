package ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;

public interface Notificador {
  void enviar(Mensaje mensaje, MedioDeContacto contacto);
}
