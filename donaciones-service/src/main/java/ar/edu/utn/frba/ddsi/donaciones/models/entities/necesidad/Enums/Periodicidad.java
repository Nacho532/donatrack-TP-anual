package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums;

import java.time.LocalDateTime;

/**
 * Cada cuánto vuelve a pedir su cantidad una necesidad recurrente (por ejemplo, 100 paquetes de fideos por semana).
 * Al terminar el período, la necesidad reinicia su cupo: lo recibido vuelve a 0 y se pide de nuevo la cantidad completa.
 */
public enum Periodicidad {
    SEMANAL,
    MENSUAL;

    /** Fin del período que empieza en {@code desde}. */
    public LocalDateTime finDelPeriodo(LocalDateTime desde) {
        return this == SEMANAL ? desde.plusWeeks(1) : desde.plusMonths(1);
    }
}
