package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Una fila de bien del formulario de donación. Se valida en el controller, solo si la fila tiene algún dato:
 * las filas vacías se ignoran.
 */
@Getter
@Setter
@NoArgsConstructor
public class BienForm {

    private String descripcion;
    private Long subcategoriaId;
    private Double cantidad;
    private UnidadMedida unidad;

    // Solo alimentos (categorías perecederas). El input type="date" envía yyyy-MM-dd
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    // Solo mobiliario y vestimenta: true nuevo, false usado, null sin indicar
    private Boolean esNuevo;

    public boolean estaVacia() {
        return (descripcion == null || descripcion.isBlank()) && subcategoriaId == null && cantidad == null
                && unidad == null && fechaVencimiento == null && esNuevo == null;
    }

    public BienRequest aRequest() {
        return new BienRequest(descripcion.trim(), subcategoriaId, cantidad, unidad, fechaVencimiento, esNuevo);
    }
}
