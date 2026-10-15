package ar.edu.utn.frba.ddsi.authentication.exceptions;

/** Email inexistente o contraseña incorrecta: el mensaje es el mismo para no revelar cuál de los dos falló. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Email o contraseña incorrectos.");
    }
}
