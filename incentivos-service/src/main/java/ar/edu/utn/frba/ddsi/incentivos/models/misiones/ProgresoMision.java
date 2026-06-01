package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProgresoMision {
    private int acumulado;

    public void sumarProgreso(){
        acumulado++;
    }
}
