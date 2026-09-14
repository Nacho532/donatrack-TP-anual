package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Hibernate lo necesita para instanciar
public class Mensaje {

  @Column(name = "asunto")
  private String asunto;

  @Column(name = "texto", nullable = false, columnDefinition = "TEXT")
  private String texto;

  public Mensaje(String asunto, String texto) {
    if (texto == null || texto.isBlank()) {
      throw new DatoInvalidoException("El texto del mensaje no puede estar vacío.");
    }
    this.asunto = asunto;
    this.texto = texto;
  }
}