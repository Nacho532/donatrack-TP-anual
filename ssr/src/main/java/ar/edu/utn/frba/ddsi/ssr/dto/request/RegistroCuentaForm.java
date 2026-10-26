package ar.edu.utn.frba.ddsi.ssr.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Datos de la cuenta que comparten los tres formularios de registro (van a authentication-service).
 * Cada subclase agrega los datos del perfil que van a donaciones-service.
 */
@Getter
@Setter
public abstract class RegistroCuentaForm {

    @NotBlank(message = "Ingresá tu email.")
    @Email(message = "Revisá el formato del email, por ejemplo: nombre@mail.com.")
    private String email;

    @NotBlank(message = "Elegí una contraseña.", groups = ConCuenta.class)
    @Size(min = 8, max = 64, message = "La contraseña debe tener entre 8 y 64 caracteres.", groups = ConCuenta.class)
    private String password;

    @NotBlank(message = "Repetí la contraseña.", groups = ConCuenta.class)
    private String passwordRepetida;

    /** Mismo criterio que authentication-service, así el email del perfil y el de la cuenta coinciden. */
    public String emailNormalizado() {
        return email == null ? null : email.trim().toLowerCase();
    }

    @AssertTrue(message = "Las contraseñas no coinciden.", groups = ConCuenta.class)
    public boolean isPasswordsCoinciden() {
        return passwordRepetida == null || passwordRepetida.isEmpty() || passwordRepetida.equals(password);
    }

    protected static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
