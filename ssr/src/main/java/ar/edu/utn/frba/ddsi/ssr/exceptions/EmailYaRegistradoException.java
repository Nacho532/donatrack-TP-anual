package ar.edu.utn.frba.ddsi.ssr.exceptions;

/** El Servicio de Autenticación ya tiene una cuenta con ese email (409). */
public class EmailYaRegistradoException extends RuntimeException {

    public EmailYaRegistradoException() {
        super("Ya hay una cuenta con este email. Ingresá con tu contraseña o usá otro email.");
    }
}
