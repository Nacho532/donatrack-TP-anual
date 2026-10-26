package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CategoriaRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.request.SubcategoriaRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.SubcategoriaRespuesta;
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

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * Categorías y subcategorías de donaciones-service (Modelo en MVC).
 * Las escrituras exigen rol ADMIN: el token de la sesión lo agrega {@link TokenSesionInterceptor}.
 */
@Component
public class CategoriasClient {

    private static final String CATEGORIAS = "/categorias";
    private static final String CATEGORIA = "/categorias/{id}";
    private static final String SUBCATEGORIAS = "/categorias/{id}/subcategorias";
    private static final String SUBCATEGORIA = "/categorias/{id}/subcategorias/{subId}";

    private final RestClient restClient;

    public CategoriasClient(@Value("${servicios.donaciones.url}") String donacionesUrl,
                            ClientHttpRequestFactory requestFactory,
                            TokenSesionInterceptor tokenSesion) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)
                .build();
    }

    /** Categorías ordenadas por nombre. */
    public List<CategoriaRespuesta> listarCategorias() {
        List<CategoriaRespuesta> categorias = llamar(() -> restClient.get().uri(CATEGORIAS).retrieve()
                .body(new ParameterizedTypeReference<List<CategoriaRespuesta>>() {}));
        return ordenar(categorias, CategoriaRespuesta::nombre);
    }

    public CategoriaRespuesta crearCategoria(CategoriaRequest categoria) {
        return llamar(() -> restClient.post().uri(CATEGORIAS).contentType(MediaType.APPLICATION_JSON)
                .body(categoria).retrieve().body(CategoriaRespuesta.class));
    }

    public void actualizarCategoria(Long id, CategoriaRequest categoria) {
        llamar(() -> restClient.put().uri(CATEGORIA, id).contentType(MediaType.APPLICATION_JSON)
                .body(categoria).retrieve().toBodilessEntity());
    }

    public void eliminarCategoria(Long id) {
        llamar(() -> restClient.delete().uri(CATEGORIA, id).retrieve().toBodilessEntity());
    }

    /** Subcategorías de una categoría, ordenadas por nombre. */
    public List<SubcategoriaRespuesta> listarSubcategorias(Long categoriaId) {
        List<SubcategoriaRespuesta> subcategorias = llamar(() -> restClient.get().uri(SUBCATEGORIAS, categoriaId).retrieve()
                .body(new ParameterizedTypeReference<List<SubcategoriaRespuesta>>() {}));
        return ordenar(subcategorias, SubcategoriaRespuesta::nombre);
    }

    public void crearSubcategoria(Long categoriaId, SubcategoriaRequest subcategoria) {
        llamar(() -> restClient.post().uri(SUBCATEGORIAS, categoriaId).contentType(MediaType.APPLICATION_JSON)
                .body(subcategoria).retrieve().toBodilessEntity());
    }

    public void actualizarSubcategoria(Long categoriaId, Long subId, SubcategoriaRequest subcategoria) {
        llamar(() -> restClient.put().uri(SUBCATEGORIA, categoriaId, subId).contentType(MediaType.APPLICATION_JSON)
                .body(subcategoria).retrieve().toBodilessEntity());
    }

    public void eliminarSubcategoria(Long categoriaId, Long subId) {
        llamar(() -> restClient.delete().uri(SUBCATEGORIA, categoriaId, subId).retrieve().toBodilessEntity());
    }

    /** Traduce las respuestas HTTP a excepciones que entiende el controller. */
    private <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para hacer esto. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException.NotFound e) {
            throw new OperacionRechazadaException("La categoría o subcategoría ya no existe. Puede que la haya eliminado otra persona.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    private static <T> List<T> ordenar(List<T> lista, java.util.function.Function<T, String> nombre) {
        if (lista == null) {
            return List.of();
        }
        return lista.stream()
                .sorted(Comparator.comparing(nombre, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }
}
