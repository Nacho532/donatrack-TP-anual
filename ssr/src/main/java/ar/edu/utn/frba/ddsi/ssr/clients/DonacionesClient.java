package ar.edu.utn.frba.ddsi.ssr.clients;

import ar.edu.utn.frba.ddsi.ssr.dto.response.ImportacionEstado;
import ar.edu.utn.frba.ddsi.ssr.dto.request.DonanteRequest;
import ar.edu.utn.frba.ddsi.ssr.config.ClientesHttpConfig;
import ar.edu.utn.frba.ddsi.ssr.config.TokenSesionInterceptor;
import ar.edu.utn.frba.ddsi.ssr.dto.request.EntidadRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.request.DonacionRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionDetalle;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionEnDeposito;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PerfilDonante;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionRegistrada;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.ImportacionResultado;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ImportacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Cliente HTTP de donaciones-service (parte del Modelo en MVC). */
@Component
public class DonacionesClient {

    private final RestClient restClient;

    /** Mismo servicio, pero con un timeout de lectura largo: un CSV de 20.000 filas tarda más de 10 s. */
    private final RestClient restClientImportacion;

    public DonacionesClient(@Value("${servicios.donaciones.url}") String donacionesUrl,
                            ClientHttpRequestFactory requestFactory,
                            TokenSesionInterceptor tokenSesion,
                            @Value("${servicios.timeout.conexion-ms:3000}") long conexionMs,
                            @Value("${servicios.timeout.importacion-ms:120000}") long importacionMs) {
        this.restClient = RestClient.builder()
                .baseUrl(donacionesUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(tokenSesion)   // token de la sesión en cada llamada
                .build();
        this.restClientImportacion = restClient.mutate()
                .requestFactory(ClientesHttpConfig.crear(conexionMs, importacionMs))
                .build();
    }

    /**
     * POST /donantes: perfil de una persona humana o jurídica.
     * @return true si se creó (201); false si la cuenta ya tenía perfil o se vinculó uno importado (200).
     */
    public boolean crearDonante(DonanteRequest donante) {
        return crear("/donantes", donante);
    }

    /** POST /entidades-beneficiarias. Mismo criterio de respuesta que {@link #crearDonante}. */
    public boolean crearEntidad(EntidadRequest entidad) {
        return crear("/entidades-beneficiarias", entidad);
    }

    /**
     * POST /donantes/importaciones (multipart, campo "file"): importación masiva de donantes.
     * Reenvía el archivo tal como lo subió la persona administradora.
     */
    /**
     * POST /donantes/importaciones?segundoPlano=true: donaciones copia el archivo, responde enseguida con el id y lo
     * procesa aparte (F06). El estado se consulta con {@link #estadoImportacion}.
     */
    public ImportacionEstado iniciarImportacion(MultipartFile archivo) {
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("file", archivo.getResource());
        try {
            return restClient.post()
                    .uri(u -> u.path("/donantes/importaciones").queryParam("segundoPlano", true).build())
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(cuerpo)
                    .retrieve()
                    .body(ImportacionEstado.class);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new ImportacionRechazadaException("No tenés permiso para importar donantes. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new ImportacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** GET /donantes/importaciones/{id}: cómo va la importación. Vacío si donaciones ya no la tiene (por ejemplo, se reinició). */
    public Optional<ImportacionEstado> estadoImportacion(java.util.UUID id) {
        try {
            return Optional.ofNullable(restClient.get().uri("/donantes/importaciones/{id}", id).retrieve().body(ImportacionEstado.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new ImportacionRechazadaException("No tenés permiso para ver la importación. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new ImportacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    public ImportacionResultado importarDonantes(MultipartFile archivo) {
        // Un MultiValueMap con un Resource se envía como multipart/form-data (FormHttpMessageConverter).
        // MultipartBodyBuilder no sirve acá: depende de las clases reactivas, que el SSR no tiene.
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("file", archivo.getResource());
        try {
            return restClientImportacion.post()
                    .uri("/donantes/importaciones")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(cuerpo)
                    .retrieve()
                    .body(ImportacionResultado.class);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new ImportacionRechazadaException("No tenés permiso para importar donantes. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new ImportacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** GET /donantes/buscar?q= (por email o documento). Solo ADMIN. */
    public List<DonanteResumen> buscarDonantes(String termino) {
        try {
            List<DonanteResumen> resultado = restClient.get()
                    .uri(u -> u.path("/donantes/buscar").queryParam("q", termino).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonanteResumen>>() {});
            return resultado == null ? List.of() : resultado;
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para buscar donantes. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /**
     * POST /donantes/deposito: alta que hace la persona administradora. Donaciones pide la cuenta a auth y
     * notificaciones le envía al donante el correo de bienvenida con su usuario y contraseña temporal.
     */
    public DonanteResumen crearDonanteEnDeposito(DonanteRequest donante) {
        try {
            return restClient.post()
                    .uri("/donantes/deposito")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(donante)
                    .retrieve()
                    .body(DonanteResumen.class);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para registrar donantes. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** GET /donantes/mi-perfil/datos: el perfil completo para editarlo (P18), o null si la cuenta no tiene perfil. */
    public PerfilDonante perfilPropio() {
        try {
            return restClient.get().uri("/donantes/mi-perfil/datos").retrieve().body(PerfilDonante.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver este perfil. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** PUT /donantes/mi-perfil: el donante guarda los cambios de su perfil (P18). */
    public void actualizarPerfilPropio(Map<String, Object> cambios) {
        try {
            restClient.put().uri("/donantes/mi-perfil").contentType(MediaType.APPLICATION_JSON).body(cambios)
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para cambiar este perfil. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** GET /donantes/mi-perfil: el donante de la cuenta del token, o vacío si la cuenta no tiene perfil (P10). */
    public Optional<DonanteResumen> miPerfil() {
        try {
            return Optional.ofNullable(restClient.get().uri("/donantes/mi-perfil").retrieve().body(DonanteResumen.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver este perfil. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /** GET /donantes/{id}: el donante elegido para registrar una donación (ADMIN) o el propio (DONANTE). */
    public DonanteResumen obtenerDonante(Long id) {
        try {
            return restClient.get().uri("/donantes/{id}", id).retrieve().body(DonanteResumen.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new OperacionRechazadaException("No encontramos a ese donante. Buscalo de nuevo.");
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver donantes. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /**
     * POST /donaciones: registra la donación recibida en el depósito. Donaciones la segmenta en donaciones
     * independientes (una por subcategoría, vencimiento y nuevo/usado), todas EN_DEPOSITO.
     */
    public DonacionRegistrada registrarDonacion(DonacionRequest donacion) {
        try {
            return restClient.post()
                    .uri("/donaciones")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(donacion)
                    .retrieve()
                    .body(DonacionRegistrada.class);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para registrar donaciones. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /**
     * GET /donaciones con filtros (los null no se envían). ADMIN, o el donante (donaciones le devuelve solo las suyas).
     */
    public List<DonacionEnDeposito> listarDonaciones(EstadoDonacion estado, Long donanteId, Long categoriaId, Long subcategoriaId) {
        return listarDonaciones(estado == null ? List.<EstadoDonacion>of() : List.of(estado), donanteId, categoriaId,
                subcategoriaId == null ? List.<Long>of() : List.of(subcategoriaId));
    }

    /** GET /donaciones con varios estados y varias subcategorías (mis donaciones, P11). Las listas vacías no filtran. */
    public List<DonacionEnDeposito> listarDonaciones(List<EstadoDonacion> estados, Long donanteId, Long categoriaId,
                                                     List<Long> subcategoriaIds) {
        try {
            List<DonacionEnDeposito> donaciones = restClient.get()
                    .uri(u -> {
                        u.path("/donaciones");
                        estados.forEach(e -> u.queryParam("estado", e.name()));
                        if (donanteId != null) u.queryParam("donanteId", donanteId);
                        if (categoriaId != null) u.queryParam("categoriaId", categoriaId);
                        subcategoriaIds.forEach(s -> u.queryParam("subcategoriaId", s));
                        return u.build();
                    })
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonacionEnDeposito>>() {});
            return donaciones == null ? List.of() : donaciones;
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver las donaciones. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /**
     * POST /donaciones/{id}/baja: si la donación venció, donaciones la pasa a VENCIDA; si no, a CANCELADA con el
     * motivo. Solo para donaciones EN_DEPOSITO. Solo ADMIN.
     */
    public DonacionEnDeposito darDeBaja(Long id, String motivo, String usuarioResponsable) {
        try {
            return restClient.post()
                    .uri("/donaciones/{id}/baja", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("motivo", motivo, "usuarioResponsable", usuarioResponsable))
                    .retrieve()
                    .body(DonacionEnDeposito.class);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para dar de baja donaciones. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    /**
     * GET /donaciones/{id} con su trazabilidad (detalle del donante, P12). Null si no existe; si es de otro donante,
     * donaciones responde 403 y se informa como sin permiso.
     */
    public DonacionDetalle detalleDonacion(Long id) {
        try {
            return restClient.get().uri("/donaciones/{id}", id).retrieve().body(DonacionDetalle.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para ver esa donación.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    // ------------------------------------------------------------------ asignación (P28)

    /** GET /donaciones/{id}. */
    public DonacionEnDeposito obtenerDonacion(Long id) {
        DonacionEnDeposito donacion = consultar(() -> restClient.get().uri("/donaciones/{id}", id).retrieve()
                .body(DonacionEnDeposito.class));
        if (donacion == null) {
            throw new OperacionRechazadaException("La donación N° " + id + " no existe.");
        }
        return donacion;
    }

    /**
     * Resultado de los algoritmos de asignación para la donación: el guardado (GET) o, si todavía no se calculó
     * (404), se calcula en el momento (POST). Solo ADMIN.
     */
    public PropuestaAsignacion propuestaDeAsignacion(Long donacionId) {
        try {
            PropuestaAsignacion guardada = restClient.get().uri("/donaciones/{id}/asignaciones", donacionId)
                    .retrieve().body(PropuestaAsignacion.class);
            if (guardada != null) {
                return guardada;
            }
        } catch (HttpClientErrorException.NotFound e) {
            // todavía no se calculó: se calcula abajo
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para asignar donaciones. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
        return calcularAsignacion(donacionId);
    }

    /** POST /donaciones/{id}/asignaciones: corre los algoritmos para la donación y guarda el resultado. Solo ADMIN. */
    public PropuestaAsignacion calcularAsignacion(Long donacionId) {
        return consultar(() -> restClient.post().uri("/donaciones/{id}/asignaciones", donacionId)
                .retrieve().body(PropuestaAsignacion.class));
    }

    /** PUT /donaciones/{id}/asignaciones/{necesidadId}: confirma la necesidad final. Solo ADMIN. */
    public void confirmarAsignacion(Long donacionId, Long necesidadId, double volumenM3, String usuarioResponsable) {
        consultar(() -> restClient.put().uri("/donaciones/{id}/asignaciones/{necesidadId}", donacionId, necesidadId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("volumenM3", volumenM3, "usuarioResponsable", usuarioResponsable))
                .retrieve().toBodilessEntity());
    }

    /** POST /asignaciones-masivas: corre los algoritmos para todas las donaciones en depósito. Devuelve cuántas. */
    public int ejecutarAsignacionMasiva() {
        String respuesta = consultar(() -> restClient.post().uri("/asignaciones-masivas").retrieve().body(String.class));
        java.util.regex.Matcher numero = java.util.regex.Pattern.compile("(\\d+)").matcher(respuesta == null ? "" : respuesta);
        return numero.find() ? Integer.parseInt(numero.group(1)) : 0;
    }

    /** Traduce las respuestas HTTP de las consultas y acciones de administración. */
    private <T> T consultar(java.util.function.Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("No tenés permiso para hacer esto. Volvé a iniciar sesión.");
        } catch (HttpClientErrorException.NotFound e) {
            throw new OperacionRechazadaException("La donación ya no existe.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }

    private boolean crear(String ruta, Object cuerpo) {
        org.springframework.http.HttpStatusCode estado;
        try {
            estado = restClient.post()
                    .uri(ruta)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
        } catch (HttpClientErrorException e) {
            throw new RegistroRechazadoException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
        if (estado.isSameCodeAs(HttpStatus.ACCEPTED)) {
            throw new ar.edu.utn.frba.ddsi.ssr.exceptions.VerificacionPendienteException(); // F21: falta confirmar el email
        }
        return estado.isSameCodeAs(HttpStatus.CREATED);
    }

    /** POST /donantes/mi-perfil/verificacion: confirma el email con el código y vincula la cuenta con el perfil (F21). */
    public void verificarVinculo(String codigo) {
        enviarVerificacion("/donantes/mi-perfil/verificacion", Map.of("codigo", codigo));
    }

    /** POST /donantes/mi-perfil/verificacion/reenviar: un código nuevo. */
    public void reenviarCodigoVinculo() {
        enviarVerificacion("/donantes/mi-perfil/verificacion/reenviar", Map.of());
    }

    private void enviarVerificacion(String ruta, Map<String, String> cuerpo) {
        try {
            restClient.post().uri(ruta).contentType(MediaType.APPLICATION_JSON).body(cuerpo).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new OperacionRechazadaException("Tu sesión venció. Volvé a ingresar.");
        } catch (HttpClientErrorException e) {
            throw new OperacionRechazadaException(MensajeDeError.de(e));
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("donaciones", e);
        }
    }
}
