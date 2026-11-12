package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CamionRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionEnRuta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionEnRevision;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionPorEntregar;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaDeEntidad;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaDetalle;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaEnCamino;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RutaDetalle;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RutaResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaPublica;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.storage.FotoGuardada;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    // ------------------------------------------------------------------ entidad beneficiaria (P19)

    /** Donaciones asignadas a la entidad que todavía no tienen ruta (GET /donaciones/entidades/{id}/pendientes). */
    public List<DonacionPorEntregar> pendientesDeEntidad(Long entidadId) {
        List<DonacionPorEntregar> pendientes = llamar(() -> restClient.get()
                .uri("/donaciones/entidades/{id}/pendientes", entidadId).retrieve()
                .body(new ParameterizedTypeReference<List<DonacionPorEntregar>>() {}));
        return pendientes == null ? List.of() : pendientes;
    }

    /** Todas las entregas a la entidad, en cualquier estado (GET /entregas/entidades/{id}). */
    public List<EntregaDeEntidad> entregasDeEntidad(Long entidadId) {
        List<EntregaDeEntidad> entregas = llamar(() -> restClient.get()
                .uri("/entregas/entidades/{id}", entidadId).retrieve()
                .body(new ParameterizedTypeReference<List<EntregaDeEntidad>>() {}));
        return entregas == null ? List.of() : entregas;
    }

    // ------------------------------------------------------------------ recepción de una entrega (P22)

    /** Una entrega (GET /entregas/{id}), o null si no existe. Logística solo devuelve las de la entidad del token. */
    public EntregaDetalle obtenerEntrega(String id) {
        return llamar(() -> {
            try {
                return restClient.get().uri("/entregas/{id}", id).retrieve().body(EntregaDetalle.class);
            } catch (HttpClientErrorException.NotFound e) {
                return null;
            }
        });
    }

    /** Confirma la recepción con las fotos ya guardadas (PATCH /entregas/{id}, estado ENTREGADA); viaja solo su id. */
    public void confirmarRecepcion(String id, List<FotoGuardada> fotos, String usuarioResponsable) {
        List<Map<String, String>> cuerpoFotos = fotos.stream()
                .map(f -> Map.of("rutaArchivo", f.id(), "nombre", f.nombre())).toList();
        llamar(() -> restClient.patch().uri("/entregas/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("estado", "ENTREGADA", "fotos", cuerpoFotos, "usuarioResponsable", usuarioResponsable))
                .retrieve().toBodilessEntity());
    }

    /** Informa que la entrega no llegó (PATCH /entregas/{id}, estado NO_RECIBIDA): queda para revisión (P30). */
    public void informarNoRecibida(String id, String motivo, String usuarioResponsable) {
        llamar(() -> restClient.patch().uri("/entregas/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("estado", "NO_RECIBIDA", "motivo", motivo, "usuarioResponsable", usuarioResponsable))
                .retrieve().toBodilessEntity());
    }

    // ------------------------------------------------------------------ panel del donante (P10) y detalle (P12)

    /** Las entregas de una donación, de la primera a la última (GET /entregas/donaciones/{id}). */
    public List<EntregaDetalle> entregasDeDonacion(Long donacionId) {
        List<EntregaDetalle> entregas = llamar(() -> restClient.get()
                .uri("/entregas/donaciones/{id}", donacionId).retrieve()
                .body(new ParameterizedTypeReference<List<EntregaDetalle>>() {}));
        return entregas == null ? List.of() : entregas;
    }

    /** Entregas en traslado de las donaciones del donante (GET /rutas/donantes/{id}/activas). */
    public List<EntregaEnCamino> enCaminoDelDonante(Long donanteId) {
        List<EntregaEnCamino> entregas = llamar(() -> restClient.get()
                .uri("/rutas/donantes/{id}/activas", donanteId).retrieve()
                .body(new ParameterizedTypeReference<List<EntregaEnCamino>>() {}));
        return entregas == null ? List.of() : entregas;
    }

    // ------------------------------------------------------------------ seguimiento de la entidad (P23)

    /** Entregas en traslado hacia la entidad, con su camión y la última ubicación (GET /rutas/entidades/{id}/activas). */
    public List<EntregaEnCamino> enCaminoAEntidad(Long entidadId) {
        List<EntregaEnCamino> entregas = llamar(() -> restClient.get()
                .uri("/rutas/entidades/{id}/activas", entidadId).retrieve()
                .body(new ParameterizedTypeReference<List<EntregaEnCamino>>() {}));
        return entregas == null ? List.of() : entregas;
    }

    // ------------------------------------------------------------------ dashboard (P24)

    /** Camiones con una ruta iniciada, con su última ubicación y el avance (GET /rutas/activas). */
    public List<CamionEnRuta> flotaEnRuta() {
        List<CamionEnRuta> flota = llamar(() -> restClient.get().uri("/rutas/activas").retrieve()
                .body(new ParameterizedTypeReference<List<CamionEnRuta>>() {}));
        return flota == null ? List.of() : flota;
    }

    // ------------------------------------------------------------------ rutas y revisión (P30)

    /** Todas las rutas (GET /rutas), con la cantidad de entregas y cómo terminaron. */
    public List<RutaResumen> listarRutas() {
        List<RutaResumen> rutas = llamar(() -> restClient.get().uri("/rutas").retrieve()
                .body(new ParameterizedTypeReference<List<RutaResumen>>() {}));
        return rutas == null ? List.of() : rutas;
    }

    /** Una ruta con sus entregas en orden (GET /rutas/{id}). */
    public RutaDetalle obtenerRuta(String id) {
        RutaDetalle ruta = llamar(() -> restClient.get().uri("/rutas/{id}", id).retrieve().body(RutaDetalle.class));
        if (ruta == null) {
            throw new OperacionRechazadaException("La ruta no existe.");
        }
        return ruta;
    }

    /**
     * Pide la planificación a demanda (POST /plan-route/planificar). Logística responde 202 si mandó lotes al
     * planificador externo (las rutas aparecen cuando este responde) o 200 con el motivo si no había nada que planificar.
     */
    public String planificar() {
        ResponseEntity<String> respuesta = llamar(() -> restClient.post().uri("/plan-route/planificar")
                .retrieve().toEntity(String.class));
        if (respuesta.getStatusCode().isSameCodeAs(HttpStatus.ACCEPTED)) {
            return "Planificación solicitada. Las rutas nuevas aparecen cuando responde el planificador.";
        }
        String cuerpo = respuesta.getBody();
        return cuerpo == null || cuerpo.isBlank() ? "No había nada para planificar." : cuerpo;
    }

    /** Donaciones pendientes de entrega que necesitan una decisión (GET /donaciones?requiereRevisionManual=true). */
    public List<DonacionEnRevision> listarEnRevision() {
        List<DonacionEnRevision> casos = llamar(() -> restClient.get()
                .uri(u -> u.path("/donaciones").queryParam("requiereRevisionManual", true).build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionEnRevision>>() {}));
        return casos == null ? List.of() : casos;
    }

    /** Entrega no recibida: la donación volvió al depósito (POST /donaciones/{id}/devolver-al-deposito). */
    public void devolverAlDeposito(Long donacionId, String motivo, String usuarioResponsable) {
        llamar(() -> restClient.post().uri("/donaciones/{id}/devolver-al-deposito", donacionId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("motivo", motivo, "usuarioResponsable", usuarioResponsable))
                .retrieve().toBodilessEntity());
    }

    /** No asignada por el planificador: vuelve a la próxima planificación (POST /donaciones/{id}/replanificar). */
    public void replanificar(Long donacionId, String usuarioResponsable) {
        llamar(() -> restClient.post().uri("/donaciones/{id}/replanificar", donacionId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("usuarioResponsable", usuarioResponsable))
                .retrieve().toBodilessEntity());
    }

    /** Asigna (o quita, con choferId null) el chofer de una ruta planificada (PUT /rutas/{id}/chofer, ADMIN). */
    public void asignarChofer(String rutaId, String choferId, String choferNombre) {
        Map<String, String> cuerpo = new java.util.HashMap<>();
        cuerpo.put("choferId", choferId);
        cuerpo.put("choferNombre", choferNombre);
        llamar(() -> restClient.put().uri("/rutas/{id}/chofer", rutaId).contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo).retrieve().toBodilessEntity());
    }

    // ------------------------------------------------------------------ chofer (P36)

    /** Las rutas del chofer de la sesión (GET /rutas/mias): la iniciada primero, después las planificadas. */
    public List<RutaResumen> misRutas() {
        List<RutaResumen> rutas = llamar(() -> restClient.get().uri("/rutas/mias").retrieve()
                .body(new ParameterizedTypeReference<List<RutaResumen>>() {}));
        return rutas == null ? List.of() : rutas;
    }

    /** Su ruta en curso con la última ubicación del camión (GET /rutas/mias/activas), para el mapa. */
    public List<CamionEnRuta> misRutasActivas() {
        List<CamionEnRuta> flota = llamar(() -> restClient.get().uri("/rutas/mias/activas").retrieve()
                .body(new ParameterizedTypeReference<List<CamionEnRuta>>() {}));
        return flota == null ? List.of() : flota;
    }

    /** El chofer indica el inicio del recorrido: las entregas pasan a En traslado (PATCH /rutas/{id}). */
    public void iniciarRuta(String rutaId) {
        llamar(() -> restClient.patch().uri("/rutas/{id}", rutaId).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("estado", "INICIADA")).retrieve().toBodilessEntity());
    }

    /** Fin del recorrido (PATCH /rutas/{id}/finalizar): el camión vuelve a estar disponible. */
    public void finalizarRuta(String rutaId) {
        llamar(() -> restClient.patch().uri("/rutas/{id}/finalizar", rutaId).retrieve().toBodilessEntity());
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
