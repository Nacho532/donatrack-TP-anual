package ar.edu.utn.frba.ddsi.ssr.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulario de alta y edición de una categoría. */
@Getter
@Setter
@NoArgsConstructor
public class CategoriaForm {

    @NotBlank(message = "Ingresá el nombre de la categoría.")
    @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres.")
    private String nombre;

    @NotBlank(message = "Ingresá una descripción de la categoría.")
    @Size(max = 255, message = "La descripción puede tener hasta 255 caracteres.")
    private String descripcion;

    /** Un checkbox sin marcar no se envía: queda en false. */
    private boolean requiereEstado;
    private boolean esPerecedero;

    public CategoriaRequest aRequest() {
        return new CategoriaRequest(nombre.trim(), descripcion.trim(), requiereEstado, esPerecedero);
    }
}
