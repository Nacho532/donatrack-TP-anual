package ar.edu.utn.frba.ddsi.notificaciones.exceptions;

public class DatoInvalidoException extends RuntimeException {
  public DatoInvalidoException(String mensaje) {
    super(mensaje);
  }
}
