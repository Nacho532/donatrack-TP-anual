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
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

/** Cliente HTTP del Servicio de Autenticación (parte del Modelo en MVC). */
@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(@Value("${servicios.auth.url}") String authUrl) {
        this.restClient = RestClient.create(authUrl);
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

    /** DELETE /auth/usuarios/{id}: compensación cuando falla el alta del perfil. */
    public void eliminarUsuario(UUID id) {
        try {
            restClient.delete()
                    .uri("/auth/usuarios/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }
}
