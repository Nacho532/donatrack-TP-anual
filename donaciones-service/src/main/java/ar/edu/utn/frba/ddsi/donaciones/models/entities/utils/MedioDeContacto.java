package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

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