package ar.edu.utn.frba.ddsi.clienteliviano.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter
public class RegistroEntidadForm {

    private String razonSocial;
    private String direccion;
    private String telefono;
    private String representanteNombre;
    private String email;
    private String password;
    private String confirmarPassword;
    private Double latitud;
    private Double longitud;

    public String validar() {
        if (RegistroDonanteForm.vacio(razonSocial) || RegistroDonanteForm.vacio(direccion)
                || RegistroDonanteForm.vacio(telefono)) {
            return "Completá razón social, dirección y teléfono de la entidad.";
        }
        if (RegistroDonanteForm.vacio(representanteNombre)) {
            return "Indicá el nombre de la persona representante.";
        }
        if (RegistroDonanteForm.vacio(email) || !email.contains("@")) {
            return "Ingresá un correo electrónico válido para la persona representante.";
        }
        if (latitud == null || longitud == null) {
            return "Marcá en el mapa dónde está la sede de la entidad.";
        }
        return RegistroDonanteForm.validarPassword(password, confirmarPassword);
    }

    public RegistroEntidadRequest toRequest() {
        return new RegistroEntidadRequest(
                razonSocial.trim(),
                direccion.trim(),
                telefono.trim(),
                List.of(new RepresentanteDTO(representanteNombre.trim(), email.trim())),
                latitud,
                longitud
        );
    }

    public void limpiarPasswords() {
        this.password = null;
        this.confirmarPassword = null;
    }


}
