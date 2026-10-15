package ar.edu.utn.frba.ddsi.authentication.models.factories;

import ar.edu.utn.frba.ddsi.authentication.exceptions.RolNoPermitidoException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Simple Factory: concentra las reglas para crear un {@link Usuario} desde el registro. */
@Component
public class UsuarioFactory {

    private final PasswordEncoder passwordEncoder;

    public UsuarioFactory(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario crearParaRegistro(String email, String password, Rol rol) {
        if (!rol.esAutoRegistrable()) {
            throw new RolNoPermitidoException(rol);
        }
        return new Usuario(normalizarEmail(email), passwordEncoder.encode(password), rol);
    }

    /** Las personas administradoras no se auto-registran: se crean de forma controlada. */
    public Usuario crearAdmin(String email, String password) {
        return new Usuario(normalizarEmail(email), passwordEncoder.encode(password), Rol.ADMIN);
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
