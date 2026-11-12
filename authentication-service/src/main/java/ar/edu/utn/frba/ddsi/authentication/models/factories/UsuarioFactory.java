package ar.edu.utn.frba.ddsi.authentication.models.factories;

import ar.edu.utn.frba.ddsi.authentication.exceptions.RolNoPermitidoException;
import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;

/** Simple Factory: concentra las reglas para crear un {@link Usuario} desde el registro. */
@Component
public class UsuarioFactory {

    private static final String CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int LARGO_PASSWORD = 12;
    private static final SecureRandom AZAR = new SecureRandom();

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

    /**
     * Cuenta para alguien que no eligió su contraseña (donantes importados por CSV).
     * La contraseña se genera al azar y se le envía por email.
     */
    public CuentaNueva crearConPasswordTemporal(String email, Rol rol) {
        String password = generarPassword();
        return new CuentaNueva(new Usuario(normalizarEmail(email), passwordEncoder.encode(password), rol), password);
    }

    /** 12 caracteres al azar (SecureRandom), sin los que se confunden al leerlos: 0/O, 1/l/I. */
    /** Cuenta ADMIN o CHOFER dada de alta por una persona administradora, con contraseña temporal. */
    public CuentaNueva crearCuentaInterna(String email, String nombre, Rol rol) {
        String password = generarPassword();
        return new CuentaNueva(new Usuario(normalizarEmail(email), passwordEncoder.encode(password), rol, nombre), password);
    }

    private static String generarPassword() {
        StringBuilder password = new StringBuilder(LARGO_PASSWORD);
        for (int i = 0; i < LARGO_PASSWORD; i++) {
            password.append(CARACTERES.charAt(AZAR.nextInt(CARACTERES.length())));
        }
        return password.toString();
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
