package ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.datoInvalidoException.DatoInvalidoException;
import lombok.Getter;

@Getter
public class Mensaje {

  private final String asunto;
  private final String texto;

  public Mensaje(String asunto, String texto) {
    if (texto == null || texto.isBlank()) {
      throw new DatoInvalidoException("El texto del mensaje no puede estar vacío.");
    }

    this.asunto = asunto;
    this.texto = texto;
  }
}