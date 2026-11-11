package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.response.NotificacionBandeja;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** notificaciones-service: la bandeja del usuario. El token de la sesión lo agrega {@link TokenSesionInterceptor}. */
@Component
public class NotificacionesClient {

    private final RestClient restClient;

    public NotificacionesClient(@Value("${servicios.notificaciones.url}") String notificacionesUrl,
                                ClientHttpRequestFactory requestFactory,
                                TokenSesionInterceptor tokenSesion) {
        this.restClient = RestClient.builder()
                .baseUrl(notificacionesUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)
                .build();
    }

    /** Las notificaciones de la cuenta de la sesión (GET /notificaciones/mias), de la más reciente a la más vieja. */
    public List<NotificacionBandeja> mias() {
        try {
            List<NotificacionBandeja> lista = restClient.get().uri("/notificaciones/mias").retrieve()
                    .body(new ParameterizedTypeReference<List<NotificacionBandeja>>() {});
            return lista == null ? List.of() : lista;
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver estas notificaciones. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("notificaciones", e);
        }
    }
}
