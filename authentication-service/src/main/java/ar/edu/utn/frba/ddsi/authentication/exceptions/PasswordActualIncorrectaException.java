package ar.edu.utn.frba.ddsi.authentication.exceptions;

/**
 * La contraseña actual no coincide al cambiarla (400 y no 401: la sesión es válida, el dato del formulario no;
 * un 401 haría que el SSR la tratara como sesión vencida).
 */
public class PasswordActualIncorrectaException extends RuntimeException {
    public PasswordActualIncorrectaException() {
        super("La contraseña actual no es correcta.");
    }
}
