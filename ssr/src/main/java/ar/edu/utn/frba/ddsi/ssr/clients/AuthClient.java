package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroUsuarioRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.UsuarioCreado;
import ar.edu.utn.frba.ddsi.ssr.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

/** Cliente HTTP del Servicio de Autenticación (parte del Modelo en MVC). */
@Component
public class AuthClient {

    /** Header con la clave compartida que exigen los endpoints internos de auth. */
    private static final String HEADER_CLAVE_INTERNA = "X-Clave-Interna";

    private final RestClient restClient;
    private final String claveInterna;

    public AuthClient(@Value("${servicios.auth.url}") String authUrl,
                      @Value("${servicios.auth.clave-interna}") String claveInterna,
                      ClientHttpRequestFactory requestFactory) {
        this.restClient = RestClient.builder()
                .baseUrl(authUrl)
                .requestFactory(requestFactory)
                .build();
        this.claveInterna = claveInterna;
    }

    /** POST /auth/login. Traduce las respuestas HTTP a excepciones que entiende el controller. */
    public LoginRespuesta login(LoginForm form) {
        try {
            return restClient.post()
                    .uri("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(form)
                    .retrieve()
                    .body(LoginRespuesta.class);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new CredencialesInvalidasException();
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }

    /** POST /auth/registro. Devuelve el id de la cuenta para vincularla con el perfil en donaciones. */
    public UsuarioCreado registrar(RegistroUsuarioRequest request) {
        try {
            return restClient.post()
                    .uri("/auth/registro")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(UsuarioCreado.class);
        } catch (HttpClientErrorException.Conflict e) {
            throw new EmailYaRegistradoException();
        } catch (HttpClientErrorException e) {
            throw new RegistroRechazadoException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }

    /**
     * DELETE /auth/usuarios/{id}: compensación cuando donaciones rechaza el perfil, y baja de una entidad.
     * Endpoint interno. Si la cuenta ya no existe (404) no hay nada que hacer.
     */
    public void eliminarUsuario(UUID id) {
        try {
            restClient.delete()
                    .uri("/auth/usuarios/{id}", id)
                    .header(HEADER_CLAVE_INTERNA, claveInterna)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            // Ya estaba borrada
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }
}
