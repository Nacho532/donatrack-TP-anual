package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Datos que llegan del formulario de entidad/necesidades.html
public record NecesidadForm(
        String tipo,
        Long subcategoriaId,
        Double cantidad,
        String unidad,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVencimiento,
        String descripcion
) {
    public boolean esValido() {
        return tipo != null && subcategoriaId != null && unidad != null
                && cantidad != null && cantidad > 0
                && descripcion != null && !descripcion.isBlank();
    }

    public CrearNecesidadRequest toRequest() {
        return new CrearNecesidadRequest(
                subcategoriaId,
                descripcion.trim(),
                cantidad,
                unidad,
                tipo,
                fechaVencimiento != null ? fechaVencimiento.atTime(23, 59) : null
        );
    }
}
