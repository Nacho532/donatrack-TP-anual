package ar.edu.utn.frba.ddsi.authentication.exceptions;

/** La cuenta pedida no existe (404). */
public class CuentaNoEncontradaException extends RuntimeException {
    public CuentaNoEncontradaException() {
        super("La cuenta no existe.");
    }
}
