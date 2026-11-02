package ar.edu.utn.frba.ddsi.incentivos.exceptions;

/** 400: el pedido tiene un dato inválido. */
public class DatoInvalidoException extends RuntimeException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
