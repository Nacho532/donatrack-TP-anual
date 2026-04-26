package ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoMedioDeContacto;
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
