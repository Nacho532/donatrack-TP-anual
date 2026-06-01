package ar.edu.utn.frba.ddsi.incentivos.models.donantes;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import lombok.Getter;

@Getter
public class Insignia {
    private Mision mision;

    public Insignia(Mision mision) {
        this.mision = mision;
    }
}
