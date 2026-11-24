package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.response.InsigniaDonante;
import ar.edu.utn.frba.ddsi.ssr.dto.response.MetricasDonante;
import ar.edu.utn.frba.ddsi.ssr.dto.response.MisionesDonante;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PerfilPublico;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingMensual;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingResumen;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Rankings de incentivos-service (Modelo en MVC). Exigen rol ADMIN: el token de la sesión lo agrega
 * {@link TokenSesionInterceptor}.
 */
@Component
public class IncentivosClient {

    private final RestClient restClient;

    public IncentivosClient(@Value("${servicios.incentivos.url}") String incentivosUrl,
                            ClientHttpRequestFactory requestFactory,
                            TokenSesionInterceptor tokenSesion) {
        this.restClient = RestClient.builder()
                .baseUrl(incentivosUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)
                .build();
    }

    /** Ranking guardado del mes; vacío si incentivos todavía no lo generó (404). */
    public Optional<RankingMensual> obtenerRanking(int anio, int mes) {
        try {
            return Optional.ofNullable(llamar(() -> restClient.get().uri("/rankings/{anio}/{mes}", anio, mes)
                    .retrieve().body(RankingMensual.class)));
        } catch (NoEncontrado e) {
            return Optional.empty();
        }
    }

    /** Genera (o vuelve a generar) a demanda el ranking de un mes (POST /rankings/{anio}/{mes}). */
    public void generarRanking(int anio, int mes) {
        llamar(() -> restClient.post().uri("/rankings/{anio}/{mes}", anio, mes).retrieve().toBodilessEntity());
    }

    /** Meses con ranking guardado, del más reciente al más viejo. */
    public List<RankingResumen> historial() {
        List<RankingResumen> meses = llamar(() -> restClient.get().uri("/rankings").retrieve()
                .body(new ParameterizedTypeReference<List<RankingResumen>>() {}));
        return meses == null ? List.of() : meses;
    }

    /**
     * Los tres primeros del último ranking (GET /rankings/destacados, público). Para la portada: si no hay ranking o
     * incentivos no responde, vacío (la sección no se muestra).
     */
    public Optional<RankingMensual> destacados() {
        try {
            return Optional.ofNullable(restClient.get().uri("/rankings/destacados").retrieve().body(RankingMensual.class));
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }

    /**
     * Categoría y misiones del donante (GET /donantes/{id}/misiones, DONANTE o ADMIN). Vacío si todavía no tiene
     * actividad en incentivos (404) o si incentivos no responde: el panel lo muestra como aviso.
     */
    public Optional<MisionesDonante> misiones(Long donanteId) {
        try {
            return Optional.ofNullable(restClient.get().uri("/donantes/{id}/misiones", donanteId).retrieve()
                    .body(MisionesDonante.class));
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }

    /** Insignias del donante, visibles y ocultas (GET /donantes/{id}/insignias); vacía si todavía no tiene actividad. */
    public List<InsigniaDonante> insignias(Long donanteId) {
        try {
            List<InsigniaDonante> insignias = llamar(() -> restClient.get().uri("/donantes/{id}/insignias", donanteId)
                    .retrieve().body(new ParameterizedTypeReference<List<InsigniaDonante>>() {}));
            return insignias == null ? List.of() : insignias;
        } catch (NoEncontrado e) {
            return List.of();
        }
    }

    /** Métricas de actividad con la evolución de los últimos {@code meses} (GET /donantes/{id}/metricas?meses=). */
    public MetricasDonante metricas(Long donanteId, int meses) {
        try {
            return llamar(() -> restClient.get()
                    .uri(u -> u.path("/donantes/{id}/metricas").queryParam("meses", meses).build(donanteId))
                    .retrieve().body(MetricasDonante.class));
        } catch (NoEncontrado e) {
            return null;
        }
    }

    /** Mostrar u ocultar una insignia en el perfil público (PATCH /donantes/{id}/insignias/{insigniaId}). */
    public void cambiarVisibilidad(Long donanteId, Long insigniaId, boolean visible) {
        try {
            llamar(() -> restClient.patch().uri("/donantes/{id}/insignias/{insigniaId}", donanteId, insigniaId)
                    .contentType(MediaType.APPLICATION_JSON).body(Map.of("visible", visible))
                    .retrieve().toBodilessEntity());
        } catch (NoEncontrado e) {
            throw new OperacionRechazadaException("Esa insignia ya no existe.");
        }
    }

    /** Categoría de un donante (GET /donantes/{id}/publico, público). Vacío si incentivos no responde. */
    public Optional<String> categoriaDe(Long donanteId) {
        try {
            PerfilPublico perfil = restClient.get().uri("/donantes/{id}/publico", donanteId).retrieve().body(PerfilPublico.class);
            return Optional.ofNullable(perfil).map(PerfilPublico::categoria);
        } catch (RestClientException e) {
            return Optional.empty();
        }
    }

    /** 404 se distingue del resto de los errores: para el ranking significa "ese mes no tiene ranking". */
    private static final class NoEncontrado extends RuntimeException {
    }

    /** Traduce las respuestas HTTP a excepciones que entiende el controller. */
    private <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoEncontrado();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para hacer esto. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("incentivos", e);
        }
    }
}
