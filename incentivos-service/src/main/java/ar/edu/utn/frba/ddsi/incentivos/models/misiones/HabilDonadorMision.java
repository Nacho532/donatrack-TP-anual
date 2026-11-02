package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Hábil Donador: una donación que alcance X cantidad de bienes. Es por donación, no acumulado: el
 * progreso es la donación más grande desde que empezó la misión.
 */
@Entity
@DiscriminatorValue(HabilDonadorMision.TIPO)
@NoArgsConstructor
public class HabilDonadorMision extends CondicionMision {

    public static final String TIPO = "HABIL_DONADOR";

    public HabilDonadorMision(int cantidadBienes) {
        super(cantidadBienes);
    }

    @Override
    public int progreso(ActividadDonante actividad, LocalDate hoy) {
        return actividad.donaciones().stream()
                .mapToInt(DonacionRegistrada::getCantidadBienes)
                .max()
                .orElse(0);
    }

    @Override
    public String descripcion() {
        return "Realizá una donación de al menos " + getObjetivo() + " bienes.";
    }

    @Override
    public String tipo() {
        return TIPO;
    }
}
