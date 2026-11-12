package ar.edu.utn.frba.ddsi.ssr.dto.request;

import ar.edu.utn.frba.ddsi.ssr.dto.enums.RolInterno;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Alta de una cuenta interna (P35). La contraseña la genera auth y llega por email: no se pide acá. */
@Getter
@Setter
@NoArgsConstructor
public class CuentaInternaForm {

    @NotBlank(message = "Ingresá el nombre.")
    @Size(max = 100, message = "El nombre puede tener hasta 100 caracteres.")
    private String nombre;

    @NotBlank(message = "Ingresá el email.")
    @Email(message = "Revisá el formato del email, por ejemplo: nombre@utnsolidaria.org.")
    private String email;

    @NotNull(message = "Elegí el rol.")
    private RolInterno rol = RolInterno.CHOFER;
}
