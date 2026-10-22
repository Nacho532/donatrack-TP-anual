package ar.edu.utn.frba.ddsi.notificaciones.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Envío de credenciales a donantes importados (notificaciones.credenciales.* en application.properties).
 *
 * @param maxPorImportacion cuántos emails de credenciales se envían como máximo por archivo CSV.
 *                          Un CSV de 20.000 filas generaría 20.000 emails: en desarrollo conviene
 *                          limitarlo (por ejemplo, 1 = solo el primero). 0 = sin límite.
 * @param urlIngreso        dirección de la pantalla de inicio de sesión del SSR, para el email
 */
@ConfigurationProperties(prefix = "notificaciones.credenciales")
public record CredencialesProperties(int maxPorImportacion, String urlIngreso) {

  public boolean tieneLimite() {
    return maxPorImportacion > 0;
  }
}
