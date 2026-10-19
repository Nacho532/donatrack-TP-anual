package ar.edu.utn.frba.ddsi.ssr.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos del formulario de inicio de sesión.
 * Es una clase con getters y setters (no un record) porque Thymeleaf enlaza los campos con th:field.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginForm {

    @NotBlank(message = "Ingresá tu email.")
    @Email(message = "Revisá el formato del email, por ejemplo: nombre@mail.com.")
    private String email;

    @NotBlank(message = "Ingresá tu contraseña.")
    private String password;
}
