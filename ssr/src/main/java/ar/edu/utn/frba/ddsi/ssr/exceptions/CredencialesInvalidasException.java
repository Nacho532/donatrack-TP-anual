package ar.edu.utn.frba.ddsi.ssr.exceptions;

/** El Servicio de Autenticación rechazó el email o la contraseña (401). */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Email o contraseña incorrectos.");
    }
}
