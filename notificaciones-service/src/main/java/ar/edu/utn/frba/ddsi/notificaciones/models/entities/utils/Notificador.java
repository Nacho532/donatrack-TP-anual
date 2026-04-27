package ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioDeContacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje.Mensaje;

public interface Notificador {
  void enviar(Mensaje mensaje, MedioDeContacto contacto);
}
