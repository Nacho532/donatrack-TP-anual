package ar.edu.utn.frba.ddsi.incentivos.infrastructure;

import ar.edu.utn.frba.ddsi.incentivos.dtos.NotificacionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NotificacionServiceAdapter {

  private final RestClient restClient;

  @Value("${notificaciones.url}")
  private String url;

  public NotificacionServiceAdapter(RestClient restClient) {
    this.restClient = restClient;
  }

  public void enviarNotificacion(NotificacionRequest request) {
    restClient.post()
        .uri(url)
        .body(request)
        .retrieve()
        .toBodilessEntity();
  }
}