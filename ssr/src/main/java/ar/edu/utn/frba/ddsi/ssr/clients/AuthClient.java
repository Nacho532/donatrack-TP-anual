package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.RolInterno;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CuentaInternaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroUsuarioRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CuentaInterna;
import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.UsuarioCreado;
import ar.edu.utn.frba.ddsi.ssr.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Cliente HTTP del Servicio de Autenticación (parte del Modelo en MVC). */
@Component
public class AuthClient {

    /** Header con la clave compartida que exigen los endpoints internos de auth. */
    private static final String HEADER_CLAVE_INTERNA = "X-Clave-Interna";

    private final RestClient restClient;
    /** Para lo que hace una persona con sesión (cuentas internas, cambio de contraseña): lleva su token. */
    private final RestClient conSesion;
    private final String claveInterna;

    public AuthClient(@Value("${servicios.auth.url}") String authUrl,
                      @Value("${servicios.auth.clave-interna}") String claveInterna,
                      ClientHttpRequestFactory requestFactory,
                      TokenSesionInterceptor tokenSesion) {
        this.restClient = RestClient.builder()
                .baseUrl(authUrl)
                .requestFactory(requestFactory)
                .build();
        this.conSesion = RestClient.builder()
                .baseUrl(authUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)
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

    // ------------------------------------------------------------------ cuentas internas (P35, solo ADMIN)

    /** GET /auth/cuentas-internas[?rol=]: todas las cuentas ADMIN y CHOFER, o solo las del rol pedido. */
    public List<CuentaInterna> cuentasInternas(RolInterno rol) {
        try {
            List<CuentaInterna> lista = conSesion.get()
                    .uri(u -> rol == null ? u.path("/auth/cuentas-internas").build()
                            : u.path("/auth/cuentas-internas").queryParam("rol", rol.name()).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CuentaInterna>>() {});
            return lista == null ? List.of() : lista;
        } catch (HttpClientErrorException e) {
            throw rechazo(e);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }

    /** POST /auth/cuentas-internas. Auth genera la contraseña y notificaciones la manda por email. */
    public CuentaInterna crearCuentaInterna(CuentaInternaForm form) {
        try {
            return conSesion.post()
                    .uri("/auth/cuentas-internas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("nombre", form.getNombre().trim(), "email", form.getEmail().trim(), "rol", form.getRol().name()))
                    .retrieve()
                    .body(CuentaInterna.class);
        } catch (HttpClientErrorException.Conflict e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (HttpClientErrorException e) {
            throw rechazo(e);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }

    /** DELETE /auth/cuentas-internas/{id}. Auth no deja borrar la propia cuenta ni la última administradora. */
    public void eliminarCuentaInterna(UUID id) {
        try {
            conSesion.delete().uri("/auth/cuentas-internas/{id}", id).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw rechazo(e);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }

    // ------------------------------------------------------------------ mi cuenta (cualquier rol)

    /** PUT /auth/mi-cuenta/password. Si la contraseña actual no coincide, auth responde 400 con su mensaje. */
    public void cambiarPassword(String actual, String nueva) {
        try {
            conSesion.put()
                    .uri("/auth/mi-cuenta/password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("actual", actual, "nueva", nueva))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw rechazo(e);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("autenticación", e);
        }
    }

    private static OperacionRechazadaException rechazo(HttpClientErrorException e) {
        if (e.getStatusCode().value() == 401 || e.getStatusCode().value() == 403) {
            return new OperacionRechazadaException("No tenés permiso para esta acción. Volvé a iniciar sesión.");
        }
        return new OperacionRechazadaException(MensajeDeError.de(e));
    }
}
