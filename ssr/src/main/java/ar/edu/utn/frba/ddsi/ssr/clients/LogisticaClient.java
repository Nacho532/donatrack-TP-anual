package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CamionRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaPublica;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Camiones de logistica-service (Modelo en MVC). Exigen rol ADMIN: el token de la sesión lo agrega
 * {@link TokenSesionInterceptor}.
 */
@Component
public class LogisticaClient {

    private static final String CAMIONES = "/camiones";
    private static final String CAMION = "/camiones/{id}";

    private final RestClient restClient;

    public LogisticaClient(@Value("${servicios.logistica.url}") String logisticaUrl,
                           ClientHttpRequestFactory requestFactory,
                           TokenSesionInterceptor tokenSesion) {
        this.restClient = RestClient.builder()
                .baseUrl(logisticaUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)
                .build();
    }

    /** Todos los camiones, ordenados por patente. */
    public List<CamionRespuesta> listarCamiones() {
        List<CamionRespuesta> camiones = llamar(() -> restClient.get().uri(CAMIONES).retrieve()
                .body(new ParameterizedTypeReference<List<CamionRespuesta>>() {}));
        if (camiones == null) {
            return List.of();
        }
        return camiones.stream()
                .sorted(Comparator.comparing(CamionRespuesta::patente, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public CamionRespuesta obtenerCamion(String id) {
        return llamar(() -> restClient.get().uri(CAMION, id).retrieve().body(CamionRespuesta.class));
    }

    public CamionRespuesta crearCamion(CamionRequest camion) {
        return llamar(() -> restClient.post().uri(CAMIONES).contentType(MediaType.APPLICATION_JSON)
                .body(camion).retrieve().body(CamionRespuesta.class));
    }

    public CamionRespuesta actualizarCamion(String id, CamionRequest camion) {
        return llamar(() -> restClient.put().uri(CAMION, id).contentType(MediaType.APPLICATION_JSON)
                .body(camion).retrieve().body(CamionRespuesta.class));
    }

    /** Solo DISPONIBLE o FUERA_DE_SERVICIO: EN_RUTA lo asigna el sistema al iniciar una ruta. */
    public CamionRespuesta cambiarEstadoCamion(String id, EstadoCamion estado) {
        return llamar(() -> restClient.patch().uri(CAMION + "/estado", id).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("estado", estado.name())).retrieve().body(CamionRespuesta.class));
    }

    public void eliminarCamion(String id) {
        llamar(() -> restClient.delete().uri(CAMION, id).retrieve().toBodilessEntity());
    }

    /** Entregas realizadas (GET /entregas?estado=ENTREGADA), las más recientes primero; hasta {@code limite}. */
    public List<EntregaPublica> listarEntregasRealizadas(int limite) {
        return listarEntregasRealizadas(false, null, limite);
    }

    /**
     * Entregas realizadas, las más recientes primero. Con {@code soloConFotos} solo las que tienen fotos de recepción;
     * con {@code desde}, solo las entregadas desde esa fecha.
     */
    public List<EntregaPublica> listarEntregasRealizadas(boolean soloConFotos, LocalDate desde, int limite) {
        List<EntregaPublica> entregas = llamar(() -> restClient.get()
                .uri(u -> {
                    u.path("/entregas").queryParam("estado", "ENTREGADA").queryParam("limite", limite);
                    if (soloConFotos) u.queryParam("conFotos", true);
                    if (desde != null) u.queryParam("desde", desde);
                    return u.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<List<EntregaPublica>>() {}));
        if (entregas == null) {
            return List.of();
        }
        return entregas.stream()
                .sorted(Comparator.comparing(EntregaPublica::fechaEntrega, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    /** Traduce las respuestas HTTP a excepciones que entiende el controller; los mensajes de logística se muestran tal cual. */
    private <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para hacer esto. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("logistica", e);
        }
    }
}
