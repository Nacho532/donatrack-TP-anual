package ar.edu.utn.frba.ddsi.incentivos.exceptions;

/** 404: el recurso pedido no existe. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
