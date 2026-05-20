package ar.edu.utn.frba.ddsi.notificaciones.models.entities.Destinatario;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.MedioDeContacto.MedioDeContacto;
import lombok.Getter;

@Getter
public class Destinatario {
    private Long id;
    private MedioDeContacto medioDeContacto;

    public Destinatario(Long id, MedioDeContacto medioDeContacto) {
        this.id = id;
        this.medioDeContacto = medioDeContacto;
    }
}
