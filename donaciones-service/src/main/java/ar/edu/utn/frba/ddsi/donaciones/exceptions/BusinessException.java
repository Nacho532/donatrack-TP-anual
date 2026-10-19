package ar.edu.utn.frba.ddsi.donaciones.exceptions;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
