package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Completitud: realizar donaciones de X categorías distintas. Cuenta la categoría del bien
 * (Alimentos, Vestimenta...), no la subcategoría.
 */
@Entity
@DiscriminatorValue(CompletitudMision.TIPO)
@NoArgsConstructor
public class CompletitudMision extends CondicionMision {

    public static final String TIPO = "COMPLETITUD";

    public CompletitudMision(int categoriasDistintas) {
        super(categoriasDistintas);
    }

    @Override
    public int progreso(ActividadDonante actividad, LocalDate hoy) {
        return (int) actividad.donaciones().stream()
                .map(DonacionRegistrada::getCategoria)
                .filter(Objects::nonNull)
                .map(categoria -> categoria.trim().toLowerCase(Locale.ROOT))
                .filter(categoria -> !categoria.isEmpty())
                .distinct()
                .count();
    }

    @Override
    public String descripcion() {
        return "Doná bienes de " + getObjetivo() + " categorías distintas.";
    }

    @Override
    public String tipo() {
        return TIPO;
    }
}
