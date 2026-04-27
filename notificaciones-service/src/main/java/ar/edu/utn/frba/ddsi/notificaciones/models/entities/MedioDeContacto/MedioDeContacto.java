package ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioDeContacto;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.utils.TipoMedioDeContacto;
import lombok.Getter;

@Getter
public class MedioDeContacto {
  TipoMedioDeContacto medio;
  String contacto;

  public MedioDeContacto(TipoMedioDeContacto medio, String contacto) {
    this.medio = medio;
    this.contacto = contacto;
  }
}