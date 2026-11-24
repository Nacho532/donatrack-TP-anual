package ar.edu.utn.frba.ddsi.ssr.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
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

    /**
     * Una candidata de la lista de coincidencias con su puesto (1, 2, 3...) y el puesto que le dio cada algoritmo,
     * por ejemplo "1° en Compatibilidad semántica · 3° en Prioridad a entidades sub-atendidas".
     */
    public record CandidataRankeada(int puesto, Candidata candidata, String detalle) {}

    /**
     * Las coincidencias ordenadas por ranking combinado: primero la que suma menos puestos entre todos los
     * algoritmos (a igual suma, queda el orden del primer algoritmo).
     */
    public List<CandidataRankeada> interseccionRankeada() {
        List<Candidata> ordenadas = new ArrayList<>(interseccion);
        ordenadas.sort(Comparator.comparingInt(this::sumaDePuestos));
        List<CandidataRankeada> resultado = new ArrayList<>();
        for (int i = 0; i < ordenadas.size(); i++) {
            resultado.add(new CandidataRankeada(i + 1, ordenadas.get(i), detalleDePuestos(ordenadas.get(i))));
        }
        return resultado;
    }

    /** Puesto (desde 1) de la necesidad en el ranking de un algoritmo; si no está, uno más que el último. */
    private static int puestoEn(List<Candidata> ranking, Long necesidadId) {
        if (ranking == null) return 1;
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i) != null && java.util.Objects.equals(ranking.get(i).necesidadId(), necesidadId)) {
                return i + 1;
            }
        }
        return ranking.size() + 1;
    }

    private int sumaDePuestos(Candidata candidata) {
        int suma = 0;
        for (List<Candidata> ranking : resultadosPorAlgoritmo) {
            suma += puestoEn(ranking, candidata.necesidadId());
        }
        return suma;
    }

    private String detalleDePuestos(Candidata candidata) {
        List<String> partes = new ArrayList<>();
        for (int i = 0; i < resultadosPorAlgoritmo.size(); i++) {
            String nombre = i < algoritmos.size() ? algoritmos.get(i) : "Algoritmo " + (i + 1);
            partes.add(puestoEn(resultadosPorAlgoritmo.get(i), candidata.necesidadId()) + "° en " + nombre);
        }
        return partes.isEmpty() ? null : String.join(" · ", partes);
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
