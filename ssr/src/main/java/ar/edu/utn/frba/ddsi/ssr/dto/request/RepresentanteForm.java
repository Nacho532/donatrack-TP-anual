package ar.edu.utn.frba.ddsi.ssr.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una fila de representante en la edición de una entidad. Las filas vacías se ignoran. */
@Getter
@Setter
@NoArgsConstructor
public class RepresentanteForm {

    private String nombre;
    private String correoElectronico;

    public RepresentanteForm(String nombre, String correoElectronico) {
        this.nombre = nombre;
        this.correoElectronico = correoElectronico;
    }

    public boolean estaVacio() {
        return (nombre == null || nombre.isBlank()) && (correoElectronico == null || correoElectronico.isBlank());
    }

    public RepresentanteRequest aRequest() {
        return new RepresentanteRequest(nombre.trim(), correoElectronico.trim().toLowerCase());
    }
}
