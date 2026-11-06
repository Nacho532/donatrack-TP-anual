package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Optional;

/**
 * Categoría y misiones de un donante (GET /donantes/{id}/misiones de incentivos-service): las de su categoría actual,
 * en orden, con su progreso. Las anteriores a la actual están completadas y las siguientes, bloqueadas.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MisionesDonante(
        String categoria,
        String siguienteCategoria,
        boolean todasCompletadas,
        List<Mision> misiones
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Mision(String nombre, String descripcion, String estado, int progreso, int objetivo, int restante,
                         boolean rachaPerdida) {

        /** Porcentaje de avance (0 a 100) para la barra. */
        public int porcentaje() {
            return objetivo <= 0 ? 100 : Math.min(100, Math.round(progreso * 100f / objetivo));
        }
    }

    public MisionesDonante {
        misiones = misiones == null ? List.of() : List.copyOf(misiones);
    }

    /** La misión en curso (la próxima a completar), si hay. */
    public Optional<Mision> actual() {
        return misiones.stream().filter(m -> "EN_CURSO".equals(m.estado())).findFirst();
    }

    public long completadas() {
        return misiones.stream().filter(m -> "COMPLETADA".equals(m.estado())).count();
    }
}
