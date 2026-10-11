package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter @Setter
public class BienForm {
    private Long subcategoriaId;
    private String descripcion;
    private Double cantidad;
    private String unidad = "UNIDADES";
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;
    private Boolean esNuevo;

    public BienRequest toRequest() {
        return new BienRequest(
                descripcion != null ? descripcion.trim() : null,
                subcategoriaId, cantidad, unidad, fechaVencimiento, esNuevo);
    }
}
