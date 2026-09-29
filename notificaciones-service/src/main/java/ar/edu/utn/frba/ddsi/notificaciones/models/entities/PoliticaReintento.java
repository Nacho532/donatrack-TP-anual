package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.DatoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.Duration;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PoliticaReintento {

  @Column(name = "max_intentos")
  private int maxIntentos;

  @Column(name = "espera_entre_intentos")
  private Duration esperaEntreIntentos;

  /**
   * @param maxIntentos         cantidad total de intentos de envío permitidos (el primero incluido)
   * @param esperaEntreIntentos cuánto esperar antes de volver a intentar
   */
  public PoliticaReintento(int maxIntentos, Duration esperaEntreIntentos) {
    if (maxIntentos < 0) {
      throw new DatoInvalidoException("La cantidad máxima de intentos no puede ser negativa.");
    }
    if (esperaEntreIntentos == null || esperaEntreIntentos.isNegative()) {
      throw new DatoInvalidoException("La espera entre intentos no puede ser nula ni negativa.");
    }
    this.maxIntentos = maxIntentos;
    this.esperaEntreIntentos = esperaEntreIntentos;
  }

  public boolean permiteReintento(int intentosRealizados) {
    return intentosRealizados < maxIntentos;
  }
}