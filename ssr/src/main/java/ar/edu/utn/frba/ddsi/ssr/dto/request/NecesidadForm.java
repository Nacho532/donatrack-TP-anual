package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import ar.edu.utn.frba.ddsi.ssr.dto.response.NecesidadResumen;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Alta y edición de una necesidad material (P20). La fecha límite solo se usa en las extraordinarias: las
 * recurrentes se renuevan en cada período y no tienen.
 */
@Getter
@Setter
@NoArgsConstructor
public class NecesidadForm {

    @NotNull(message = "Elegí qué bien necesitan.")
    private Long subcategoriaId;

    @NotBlank(message = "Contá brevemente para qué lo necesitan.")
    @Size(max = 255, message = "La descripción puede tener hasta 255 caracteres.")
    private String descripcion;

    @NotNull(message = "Ingresá la cantidad.")
    @Positive(message = "La cantidad tiene que ser mayor a 0.")
    private Double cantidad;

    @NotNull(message = "Elegí la unidad.")
    private UnidadMedida unidad;

    @NotNull(message = "Elegí si es recurrente o extraordinaria.")
    private TipoNecesidad tipo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaLimite;

    public static NecesidadForm desde(NecesidadResumen necesidad) {
        NecesidadForm form = new NecesidadForm();
        form.setSubcategoriaId(necesidad.subcategoriaId());
        form.setDescripcion(necesidad.descripcion());
        form.setCantidad(necesidad.cantidadRequerida());
        form.setUnidad(necesidad.unidad());
        form.setTipo(necesidad.extraordinaria() ? TipoNecesidad.EXTRAORDINARIA : TipoNecesidad.RECURRENTE);
        form.setFechaLimite(necesidad.fechaVencimiento() == null ? null : necesidad.fechaVencimiento().toLocalDate());
        return form;
    }

    /** La fecha límite se manda como fin de ese día, y solo si es extraordinaria. */
    public NecesidadRequest aRequest() {
        String fecha = tipo == TipoNecesidad.EXTRAORDINARIA && fechaLimite != null
                ? fechaLimite.atTime(23, 59, 59).toString() : null;
        return new NecesidadRequest(subcategoriaId, descripcion.trim(), cantidad, unidad.name(), tipo.name(), fecha);
    }
}
