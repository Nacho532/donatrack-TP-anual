package ar.edu.utn.frba.ddsi.notificaciones.models.entities.mensaje;

import lombok.Getter;

@Getter
public class Mensaje {

  private final String asunto;
  private final String texto;

  public Mensaje(String asunto, String texto) {
    this.asunto = asunto;
    this.texto = texto;
  }
}