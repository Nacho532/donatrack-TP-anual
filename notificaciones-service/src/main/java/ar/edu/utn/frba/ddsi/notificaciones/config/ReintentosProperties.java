package ar.edu.utn.frba.ddsi.notificaciones.config;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.PoliticaReintento;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Política de reintentos de envío (notificaciones.reintentos.* en application.properties).
 *
 * @param maxIntentos cantidad total de intentos por notificación (el primero incluido)
 * @param espera      tiempo entre intentos
 * @param cola        cola que consume los reintentos
 * @param colaEspera  cola sin consumidores donde el mensaje "duerme" hasta que vence su TTL
 */
@ConfigurationProperties(prefix = "notificaciones.reintentos")
public record ReintentosProperties(int maxIntentos, Duration espera, String cola, String colaEspera) {

  public PoliticaReintento politica() {
    return new PoliticaReintento(maxIntentos, espera);
  }
}
