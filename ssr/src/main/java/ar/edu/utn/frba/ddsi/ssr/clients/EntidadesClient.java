package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.request.EntidadActualizacionRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.request.NecesidadRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.NecesidadResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Entidades beneficiarias de donaciones-service (Modelo en MVC). Editar y dar de baja exigen rol ADMIN:
 * el token de la sesión lo agrega {@link TokenSesionInterceptor}.
 */
@Component
public class EntidadesClient {

    private static final String ENTIDADES = "/entidades-beneficiarias";
    private static final String ENTIDAD = "/entidades-beneficiarias/{id}";

    /** Respuesta de la baja: el id de la cuenta en auth, para quitarle también el acceso. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntidadEliminada(Long id, UUID usuarioId) {
    }

    private final RestClient restClient;

    public EntidadesClient(@Value("${servicios.donaciones.url}") String donacionesUrl,
                           ClientHttpRequestFactory requestFactory,
                           TokenSesionInterceptor tokenSesion) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)
                .build();
    }

    /** Listado para donantes (GET /entidades-beneficiarias/resumen?q=), ordenado por razón social. */
    public List<EntidadResumen> resumenEntidades(String q) {
        List<EntidadResumen> entidades = llamar(() -> restClient.get()
                .uri(u -> {
                    u.path("/entidades-beneficiarias/resumen");
                    if (q != null && !q.isBlank()) u.queryParam("q", q);
                    return u.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<List<EntidadResumen>>() {}));
        return entidades == null ? List.of() : entidades;
    }

    /** Entidades ordenadas por razón social. */
    public List<EntidadRespuesta> listarEntidades() {
        List<EntidadRespuesta> entidades = llamar(() -> restClient.get().uri(ENTIDADES).retrieve()
                .body(new ParameterizedTypeReference<List<EntidadRespuesta>>() {}));
        if (entidades == null) {
            return List.of();
        }
        return entidades.stream()
                .sorted(Comparator.comparing(EntidadRespuesta::razonSocial, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public EntidadRespuesta obtenerEntidad(Long id) {
        return llamar(() -> restClient.get().uri(ENTIDAD, id).retrieve().body(EntidadRespuesta.class));
    }

    public EntidadRespuesta actualizarEntidad(Long id, EntidadActualizacionRequest entidad) {
        return llamar(() -> restClient.put().uri(ENTIDAD, id).contentType(MediaType.APPLICATION_JSON)
                .body(entidad).retrieve().body(EntidadRespuesta.class));
    }

    /** Baja de la entidad y sus necesidades. Devuelve el id de su cuenta (o null si no tenía). */
    public EntidadEliminada eliminarEntidad(Long id) {
        return llamar(() -> restClient.delete().uri(ENTIDAD, id).retrieve().body(EntidadEliminada.class));
    }

    public List<NecesidadResumen> listarNecesidades(Long entidadId) {
        List<NecesidadResumen> necesidades = llamar(() -> restClient.get().uri(ENTIDAD + "/necesidades", entidadId)
                .retrieve().body(new ParameterizedTypeReference<List<NecesidadResumen>>() {}));
        return necesidades == null ? List.of() : necesidades;
    }

    // ------------------------------------------------------------------ necesidades de la entidad (P20)

    public NecesidadResumen obtenerNecesidad(Long entidadId, Long necesidadId) {
        return deNecesidad(() -> restClient.get().uri(ENTIDAD + "/necesidades/{necesidadId}", entidadId, necesidadId)
                .retrieve().body(NecesidadResumen.class));
    }

    public void crearNecesidad(Long entidadId, NecesidadRequest necesidad) {
        deNecesidad(() -> restClient.post().uri(ENTIDAD + "/necesidades", entidadId).contentType(MediaType.APPLICATION_JSON)
                .body(necesidad).retrieve().toBodilessEntity());
    }

    public void actualizarNecesidad(Long entidadId, Long necesidadId, NecesidadRequest necesidad) {
        deNecesidad(() -> restClient.put().uri(ENTIDAD + "/necesidades/{necesidadId}", entidadId, necesidadId)
                .contentType(MediaType.APPLICATION_JSON).body(necesidad).retrieve().toBodilessEntity());
    }

    /** Donaciones la rechaza (409) si la necesidad ya tiene donaciones asignadas; el motivo se muestra tal cual. */
    public void eliminarNecesidad(Long entidadId, Long necesidadId) {
        deNecesidad(() -> restClient.delete().uri(ENTIDAD + "/necesidades/{necesidadId}", entidadId, necesidadId)
                .retrieve().toBodilessEntity());
    }

    private <T> T deNecesidad(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new OperacionRechazadaException("Tu sesión venció. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException.NotFound e) {
            throw new OperacionRechazadaException("La necesidad ya no existe.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** PUT /entidades-beneficiarias/mi-entidad: la entidad de la sesión guarda los cambios de su perfil (P18). */
    public EntidadRespuesta actualizarMiEntidad(Map<String, Object> cambios) {
        return llamar(() -> restClient.put().uri("/entidades-beneficiarias/mi-entidad")
                .contentType(MediaType.APPLICATION_JSON).body(cambios).retrieve().body(EntidadRespuesta.class));
    }

    /**
     * La entidad de quien inició sesión (GET /entidades-beneficiarias/mi-entidad, rol ENTIDAD). Donaciones la busca
     * por el usuario del token. Vacío si la cuenta no tiene entidad (404).
     */
    public Optional<EntidadRespuesta> miEntidad() {
        try {
            return Optional.ofNullable(restClient.get().uri("/entidades-beneficiarias/mi-entidad").retrieve()
                    .body(EntidadRespuesta.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver esta entidad. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** Traduce las respuestas HTTP a excepciones que entiende el controller; los motivos de donaciones se muestran tal cual. */
    private <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para hacer esto. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException.NotFound e) {
            throw new OperacionRechazadaException("La entidad ya no existe. Puede que la haya dado de baja otra persona.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }
}
