package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Embeddable
public class ProgresoMision {
    private int acumulado;

    public void sumarProgreso(){
        acumulado++;
    }
}
