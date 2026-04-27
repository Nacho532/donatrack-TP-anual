package ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaDeReintento;

import ar.edu.utn.frba.ddsi.notificaciones.exceptions.datoInvalidoException.DatoInvalidoException;
import java.time.Duration;

public class PoliticaReintento {
  private final int maxIntentos;
  private final Duration esperaEntreIntentos;

  public PoliticaReintento(int maxIntentos, Duration esperaEntreIntentos) {
    if (maxIntentos < 0) {
      throw new DatoInvalidoException("La cantidad máxima de intentos no puede ser negativa.");
    }
    if (esperaEntreIntentos == null || esperaEntreIntentos.isNegative()) {
      throw new DatoInvalidoException(
          "La espera entre intentos no puede ser nula ni negativa."
      );
    }

    this.maxIntentos = maxIntentos;
    this.esperaEntreIntentos = esperaEntreIntentos;
  }

  public boolean permiteReintento(int intentosRealizados) {
    return intentosRealizados < maxIntentos;
  }
}

