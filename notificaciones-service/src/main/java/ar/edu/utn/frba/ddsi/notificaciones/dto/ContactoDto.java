package ar.edu.utn.frba.ddsi.notificaciones.dto;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;

public record ContactoDto(TipoMedioDeContacto medio, String contacto) {

  public ContactoDto {
    if (medio == null) {
      throw new DatoInvalidoException("Cada contacto necesita un medio (EMAIL, TELEFONO o WHATSAPP).");
    }
    if (contacto == null || contacto.isBlank()) {
      throw new DatoInvalidoException("Cada contacto necesita un mail o teléfono.");
    }
  }

  public MedioDeContacto aMedioDeContacto() {
    return new MedioDeContacto(medio, contacto);
  }
}
