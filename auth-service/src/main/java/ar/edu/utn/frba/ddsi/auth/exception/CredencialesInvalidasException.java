package ar.edu.utn.frba.ddsi.auth.exception;

public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("credenciales invalidas");
    }
}
