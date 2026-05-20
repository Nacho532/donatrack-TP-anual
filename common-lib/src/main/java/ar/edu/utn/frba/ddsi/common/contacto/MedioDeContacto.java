package ar.edu.utn.frba.ddsi.common.contacto;

import lombok.Getter;

@Getter
public class MedioDeContacto {
    private TipoMedioDeContacto medio;
    private String contacto;

    public MedioDeContacto(TipoMedioDeContacto medio, String contacto) {
        this.medio = medio;
        this.contacto = contacto;
    }
}
