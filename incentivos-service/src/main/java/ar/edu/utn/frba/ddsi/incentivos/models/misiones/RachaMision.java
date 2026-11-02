package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Racha: realizar una donación durante X meses consecutivos.
 *
 * <p>Se cuentan los meses seguidos con al menos una donación, hacia atrás desde el mes actual. Si
 * este mes todavía no donó, la racha sigue viva hasta que el mes termine, así que se cuenta desde el
 * mes anterior. Un mes completo sin donar corta la racha y el progreso vuelve a 0.</p>
 */
@Entity
@DiscriminatorValue(RachaMision.TIPO)
@NoArgsConstructor
public class RachaMision extends CondicionMision {

    public static final String TIPO = "RACHA";

    public RachaMision(int mesesConsecutivos) {
        super(mesesConsecutivos);
    }

    @Override
    public int progreso(ActividadDonante actividad, LocalDate hoy) {
        Set<YearMonth> mesesConDonacion = actividad.donaciones().stream()
                .map(DonacionRegistrada::getFecha)
                .map(YearMonth::from)
                .collect(Collectors.toSet());

        YearMonth mes = YearMonth.from(hoy);
        if (!mesesConDonacion.contains(mes)) {
            mes = mes.minusMonths(1);
        }
        int meses = 0;
        while (mesesConDonacion.contains(mes)) {
            meses++;
            mes = mes.minusMonths(1);
        }
        return meses;
    }

    @Override
    public boolean perdioProgreso(ActividadDonante actividad, LocalDate hoy) {
        return !actividad.donaciones().isEmpty() && progreso(actividad, hoy) == 0;
    }

    @Override
    public String descripcion() {
        return "Realizá al menos una donación por mes durante " + getObjetivo() + " meses seguidos.";
    }

    @Override
    public String tipo() {
        return TIPO;
    }
}
