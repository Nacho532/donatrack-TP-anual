package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.canales;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.Mensaje;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;

public interface Notificador {
  TipoMedioDeContacto getTipo();
  void enviar(Mensaje mensaje, MedioDeContacto contacto);
}
