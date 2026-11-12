package ar.edu.utn.frba.ddsi.ssr.dto.response;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Una donación con su trazabilidad (GET /donaciones/{id} de donaciones-service): datos, bienes, fotos, historial de
 * estados y la entidad a la que se asignó. La usa el detalle del donante (P12).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionDetalle(
        Long id,
        double cantidadTotal,
        UnidadMedida unidad,
        String subcategoriaNombre,
        LocalDate fechaVencimiento,
        Boolean esNuevo,
        EstadoDonacion estado,
        List<DonacionEnDeposito.Bien> bienesAsociados,
        List<DonacionEnDeposito.CambioDeEstado> historial,
        List<Foto> fotos,
        Long donanteId,
        Long entidadBeneficiariaId,
        String entidadRazonSocial,
        LocalDateTime fechaRegistro
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Foto(String archivoId, String nombre) {}

    public DonacionDetalle {
        bienesAsociados = bienesAsociados == null ? List.of() : List.copyOf(bienesAsociados);
        historial = historial == null ? List.of() : List.copyOf(historial);
        fotos = fotos == null ? List.of() : List.copyOf(fotos);
    }

    public String cantidadTexto() {
        return DonacionEnDeposito.cantidadTexto(cantidadTotal, unidad);
    }

    /** "Nuevo", "Usado" o vacío si la categoría no lo pide. */
    public String condicionTexto() {
        return esNuevo == null ? "" : (esNuevo ? "Nuevo" : "Usado");
    }

    /** Los cambios de estado en orden: del registro al último. */
    public List<DonacionEnDeposito.CambioDeEstado> lineaDeTiempo() {
        return historial.stream()
                .sorted(Comparator.comparing(DonacionEnDeposito.CambioDeEstado::fecha, Comparator.nullsFirst(Comparator.naturalOrder())))
                .toList();
    }

    /** Fecha en la que se registró en el depósito: la que manda donaciones (F09) o, si no vino, el primer cambio de estado. */
    @Override
    public LocalDateTime fechaRegistro() {
        if (fechaRegistro != null) {
            return fechaRegistro;
        }
        return lineaDeTiempo().isEmpty() ? null : lineaDeTiempo().getFirst().fecha();
    }
}
