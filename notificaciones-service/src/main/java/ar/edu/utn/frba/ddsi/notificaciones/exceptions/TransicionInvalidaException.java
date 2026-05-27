package ar.edu.utn.frba.ddsi.notificaciones.exceptions;

public class TransicionInvalidaException extends RuntimeException {
  public TransicionInvalidaException(String mensaje) {
    super(mensaje);
  }
}
