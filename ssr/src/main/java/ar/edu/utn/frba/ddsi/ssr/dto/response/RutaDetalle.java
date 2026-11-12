package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoRuta;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Ruta con sus entregas (GET /rutas/{id} de logistica-service). Solo los campos que usa la pantalla. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RutaDetalle(
        String id,
        Camion camion,
        LocalDate fecha,
        EstadoRuta estado,
        List<Entrega> entregas,
        String choferId,
        String choferNombre
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Camion(String patente) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Donacion(Long donacionId, String subcategoria, double cantidad, Double latitud, Double longitud) {

        /** Coordenadas del destino (las de la entidad, F08). */
        public boolean tieneUbicacion() {
            return latitud != null && longitud != null;
        }

        /** Enlace a OpenStreetMap con el destino marcado, para el chofer. */
        public String enlaceMapa() {
            return "https://www.openstreetmap.org/?mlat=" + latitud + "&mlon=" + longitud + "#map=17/" + latitud + "/" + longitud;
        }

        /** "24", "2,5": sin decimales de más. */
        public String cantidadTexto() {
            return java.math.BigDecimal.valueOf(cantidad).stripTrailingZeros().toPlainString().replace('.', ',');
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Entrega(
            String id,
            Donacion donacion,
            Long entidadBeneficiariaId,
            String direccionDestino,
            int orden,
            EstadoEntrega estado,
            LocalDateTime fechaEntrega,
            String justificacionFallo
    ) {}

    public RutaDetalle {
        entregas = entregas == null ? List.of()
                : entregas.stream().sorted(Comparator.comparingInt(Entrega::orden)).toList();
    }

    public String patente() {
        return camion == null ? null : camion.patente();
    }
}
