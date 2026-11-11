package ar.edu.utn.frba.ddsi.notificaciones.security;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.TipoDestinatario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Map;

/**
 * A qué destinatario corresponde la cuenta del token. Notificaciones conoce a los destinatarios por tipo + el id que
 * les da donaciones, no por cuenta de auth: se lo pregunta a donaciones-service con el mismo token
 * ({@code /donantes/mi-perfil} o {@code /entidades-beneficiarias/mi-entidad}), igual que logística e incentivos.
 */
@Component
public class PerfilDeLaCuenta {

  /** El destinatario de la cuenta. */
  public record Perfil(TipoDestinatario tipo, Long id) {}

  private final RestClient restClient;

  public PerfilDeLaCuenta(@Value("${donaciones.service.url}") String donacionesUrl) {
    SimpleClientHttpRequestFactory tiempos = new SimpleClientHttpRequestFactory();
    tiempos.setConnectTimeout(Duration.ofSeconds(3));
    tiempos.setReadTimeout(Duration.ofSeconds(5));
    this.restClient = RestClient.builder().baseUrl(donacionesUrl).requestFactory(tiempos).build();
  }

  /**
   * El perfil según el rol (DONANTE o ENTIDAD), o null si la cuenta no tiene uno.
   *
   * @throws IllegalStateException si no se pudo consultar a donaciones
   */
  public Perfil de(String rol, String authorization) {
    TipoDestinatario tipo;
    String ruta;
    if ("DONANTE".equals(rol)) {
      tipo = TipoDestinatario.DONANTE;
      ruta = "/donantes/mi-perfil";
    } else if ("ENTIDAD".equals(rol)) {
      tipo = TipoDestinatario.ENTIDAD_BENEFICIARIA;
      ruta = "/entidades-beneficiarias/mi-entidad";
    } else {
      return null;
    }
    try {
      Map<?, ?> perfil = restClient.get().uri(ruta).header(HttpHeaders.AUTHORIZATION, authorization)
          .retrieve().body(Map.class);
      Object id = perfil == null ? null : perfil.get("id");
      return id instanceof Number numero ? new Perfil(tipo, numero.longValue()) : null;
    } catch (HttpClientErrorException e) {
      return null; // la cuenta no tiene ese perfil
    } catch (RestClientException e) {
      throw new IllegalStateException("No se pudo contactar al servicio de donaciones: " + e.getMessage(), e);
    }
  }
}
