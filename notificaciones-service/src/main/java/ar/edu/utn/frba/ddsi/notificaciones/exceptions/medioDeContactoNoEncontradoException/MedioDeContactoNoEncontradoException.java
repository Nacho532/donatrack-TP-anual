package ar.edu.utn.frba.ddsi.notificaciones.exceptions.medioDeContactoNoEncontradoException;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;

public class MedioDeContactoNoEncontradoException extends RuntimeException {
  public MedioDeContactoNoEncontradoException(String mensaje) {
    super(mensaje);
  }
}

