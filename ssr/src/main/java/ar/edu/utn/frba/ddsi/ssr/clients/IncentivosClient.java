package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingMensual;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingResumen;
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

    /** Meses con ranking guardado, del más reciente al más viejo. */
    public List<RankingResumen> historial() {
        List<RankingResumen> meses = llamar(() -> restClient.get().uri("/rankings").retrieve()
                .body(new ParameterizedTypeReference<List<RankingResumen>>() {}));
        return meses == null ? List.of() : meses;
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
