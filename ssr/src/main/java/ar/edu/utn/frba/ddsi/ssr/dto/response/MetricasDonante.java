package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Métricas de actividad del donante (GET /donantes/{id}/metricas de incentivos-service): acumulado, mes actual y
 * anterior (comparación mensual), evolución de los últimos meses y posición en el último ranking.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MetricasDonante(
        Totales acumulado,
        Totales periodoActual,
        Totales mesAnterior,
        List<Mes> evolucion,
        Posicion ranking
) {

    private static final Locale ES = Locale.forLanguageTag("es-AR");

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Totales(long donaciones, long bienes, long entregasExitosas, long organizacionesAyudadas,
                          long misionesCumplidas) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Mes(int anio, int mes, long donaciones, long bienes, long entregasExitosas) {
        /** "nov" (con el año si no es el del último mes de la serie lo agrega la vista). */
        public String etiqueta() {
            return Month.of(mes).getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        }

        public String etiquetaLarga() {
            return Month.of(mes).getDisplayName(TextStyle.FULL, ES) + " " + anio;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Posicion(int anio, int mes, int posicion, int misionesCumplidas, int participantes) {
        public String periodo() {
            return Month.of(mes).getDisplayName(TextStyle.FULL, ES) + " " + anio;
        }
    }

    public MetricasDonante {
        evolucion = evolucion == null ? List.of() : List.copyOf(evolucion);
    }

    /** El máximo de donaciones de un mes: la escala de las barras (al menos 1, para no dividir por cero). */
    public long maximoMensual() {
        return Math.max(1, evolucion.stream().mapToLong(Mes::donaciones).max().orElse(0));
    }

    /** Alto de la barra de un mes, en porcentaje de la escala. */
    public int altura(Mes mes) {
        return (int) Math.round(mes.donaciones() * 100.0 / maximoMensual());
    }

    /** Diferencia de donaciones entre este mes y el anterior. */
    public long diferenciaMensual() {
        long actual = periodoActual == null ? 0 : periodoActual.donaciones();
        long anterior = mesAnterior == null ? 0 : mesAnterior.donaciones();
        return actual - anterior;
    }
}
