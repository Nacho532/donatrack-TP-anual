package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Condición que hay que cumplir para completar una misión (Strategy). Cada tipo de misión del TP
 * es una subclase: Racha, Completitud, Hábil Donador y Donaciones Exitosas.
 *
 * <p>El progreso no se guarda: se calcula con la actividad del donante desde que empezó la misión.
 * Así la Racha puede perder lo acumulado (un mes sin donar) sin que nadie tenga que "descontarlo",
 * y el valor siempre coincide con los datos.</p>
 *
 * <p>Se persiste en una sola tabla (SINGLE_TABLE) con la columna "tipo": todas comparten el objetivo
 * y ninguna tiene campos propios.</p>
 */
@Entity
@Table(name = "condicion_mision")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class CondicionMision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Meses, categorías, bienes o entregas, según el tipo. */
    @Column(nullable = false)
    private int objetivo;

    protected CondicionMision(int objetivo) {
        if (objetivo <= 0) {
            throw new IllegalArgumentException("El objetivo de una misión tiene que ser mayor a 0.");
        }
        this.objetivo = objetivo;
    }

    /** Progreso con la actividad dada, evaluado en la fecha {@code hoy}. */
    public abstract int progreso(ActividadDonante actividad, LocalDate hoy);

    /** Texto para mostrarle al donante qué tiene que hacer. */
    public abstract String descripcion();

    /** Igual al valor del discriminador: RACHA, COMPLETITUD, HABIL_DONADOR o DONACIONES_EXITOSAS. */
    public abstract String tipo();

    public boolean seCumple(int progreso) {
        return progreso >= objetivo;
    }

    /** Si el donante tenía progreso y lo perdió. Solo la Racha puede perderlo. */
    public boolean perdioProgreso(ActividadDonante actividad, LocalDate hoy) {
        return false;
    }
}
