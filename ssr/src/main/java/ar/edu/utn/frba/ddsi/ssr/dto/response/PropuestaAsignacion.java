package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de los algoritmos de asignación para una donación (GET/POST /donaciones/{id}/asignaciones de
 * donaciones-service). Si los algoritmos coinciden, {@code interseccion} trae las necesidades que aparecieron en
 * todos; si no, {@code resultadosPorAlgoritmo} trae el ranking de cada uno (hasta 10), en el orden de {@code algoritmos}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PropuestaAsignacion(
        boolean huboInterseccion,
        List<String> algoritmos,
        List<Candidata> interseccion,
        List<List<Candidata>> resultadosPorAlgoritmo
) {

    /** Una necesidad candidata de una entidad beneficiaria. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Candidata(
            Long necesidadId,
            Long entidadId,
            String razonSocial,
            String descripcionNecesidad,
            BigDecimal cantidadRequerida,
            String tipoUrgencia
    ) {
        public String tipoTexto() {
            return "EXTRAORDINARIA".equals(tipoUrgencia) ? "Extraordinaria" : "Recurrente";
        }

        public boolean extraordinaria() {
            return "EXTRAORDINARIA".equals(tipoUrgencia);
        }

        public String cantidadTexto() {
            return cantidadRequerida == null ? "—"
                    : cantidadRequerida.stripTrailingZeros().toPlainString().replace('.', ',');
        }
    }

    /** El ranking de un algoritmo, con su nombre. */
    public record Ranking(String algoritmo, List<Candidata> candidatas) {}

    public PropuestaAsignacion {
        algoritmos = algoritmos == null ? List.of() : List.copyOf(algoritmos);
        interseccion = interseccion == null ? List.of() : List.copyOf(interseccion);
        resultadosPorAlgoritmo = resultadosPorAlgoritmo == null ? List.of() : List.copyOf(resultadosPorAlgoritmo);
    }

    /** Los rankings de cada algoritmo con su nombre (solo cuando no coincidieron). */
    public List<Ranking> rankings() {
        List<Ranking> rankings = new ArrayList<>();
        for (int i = 0; i < resultadosPorAlgoritmo.size(); i++) {
            String nombre = i < algoritmos.size() ? algoritmos.get(i) : "Algoritmo " + (i + 1);
            rankings.add(new Ranking(nombre, resultadosPorAlgoritmo.get(i) == null ? List.of() : resultadosPorAlgoritmo.get(i)));
        }
        return rankings;
    }

    /** No hay ninguna necesidad candidata (ninguna entidad pidió esta subcategoría). */
    public boolean sinCandidatas() {
        return interseccion.isEmpty() && rankings().stream().allMatch(r -> r.candidatas().isEmpty());
    }

    /** Busca una candidata por necesidad (para el mensaje de confirmación). */
    public Candidata candidata(Long necesidadId) {
        return java.util.stream.Stream.concat(interseccion.stream(),
                        resultadosPorAlgoritmo.stream().filter(java.util.Objects::nonNull).flatMap(List::stream))
                .filter(c -> c.necesidadId() != null && c.necesidadId().equals(necesidadId))
                .findFirst().orElse(null);
    }
}
