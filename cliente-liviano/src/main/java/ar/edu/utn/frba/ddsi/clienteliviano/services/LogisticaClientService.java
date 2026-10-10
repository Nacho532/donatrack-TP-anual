package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionAEntregarDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntregaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.FotoDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RutaDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// logistica-service no tiene endpoints "por entidad": se traen rutas/pendientes y se filtra acá
@Service
public class LogisticaClientService {

    private final RestClient restClient;

    public LogisticaClientService(@Value("${logistica.service.url}") String logisticaServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(logisticaServiceUrl)
                .build();
    }

    public List<EntregaDTO> obtenerEntregasDeEntidad(Long entidadId) {
        return obtenerRutas(null).stream()
                .flatMap(r -> entregasDe(r).stream())
                .filter(e -> entidadId.equals(e.entidadBeneficiariaId()))
                .toList();
    }

    public List<EntregaDTO> obtenerEntregasEnTraslado(Long entidadId) {
        return obtenerEntregasDeEntidad(entidadId).stream()
                .filter(EntregaDTO::estaEnTraslado)
                .toList();
    }

    // Donaciones asignadas a la entidad que todavía esperan en el depósito.
    // Logística no borra la pendiente al planificarla, así que se descartan las que ya tienen entrega.
    public List<DonacionAEntregarDTO> obtenerPendientesDeEntidad(Long entidadId, List<EntregaDTO> entregasDeEntidad) {
        Set<Long> donacionesConEntrega = entregasDeEntidad.stream()
                .map(EntregaDTO::donacion)
                .filter(Objects::nonNull)
                .map(DonacionAEntregarDTO::donacionId)
                .collect(Collectors.toSet());

        return obtenerPendientes().stream()
                .filter(d -> entidadId.equals(d.entidadBeneficiariaId()))
                .filter(d -> !donacionesConEntrega.contains(d.donacionId()))
                .toList();
    }

    public List<CamionEnRutaDTO> obtenerCamionesEnRutaHacia(Long entidadId) {
        return obtenerRutas("INICIADA").stream()
                .flatMap(ruta -> entregasDe(ruta).stream()
                        .filter(e -> entidadId.equals(e.entidadBeneficiariaId()) && e.estaEnTraslado())
                        .map(e -> new CamionEnRutaDTO(
                                ruta.camion() != null ? ruta.camion().patente() : e.patenteCamion(),
                                e.descripcionCarga(),
                                paradasAntes(ruta, e),
                                avancePorcentaje(ruta))))
                .toList();
    }

    // Entregas confirmadas con evidencia, las más recientes primero
    public List<EntregaDTO> obtenerEntregasConFotos() {
        return obtenerRutas(null).stream()
                .flatMap(r -> entregasDe(r).stream())
                .filter(e -> "ENTREGADA".equals(e.estado()) && e.tieneFotos())
                .sorted(Comparator.comparing(EntregaDTO::fechaEntrega,
                        Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder())))
                .toList();
    }

    public void confirmarRecepcion(String entregaId, List<FotoDTO> fotos, String usuarioResponsable) {
        actualizarEstadoEntrega(entregaId, new ActualizarEstadoEntregaRequest("ENTREGADA", fotos, null, usuarioResponsable));
    }

    public void registrarNoRecibida(String entregaId, String motivo, String usuarioResponsable) {
        actualizarEstadoEntrega(entregaId, new ActualizarEstadoEntregaRequest("NO_RECIBIDA", null, motivo, usuarioResponsable));
    }

    // Si falla se propaga para que el controller avise al usuario
    private void actualizarEstadoEntrega(String entregaId, ActualizarEstadoEntregaRequest request) {
        restClient.patch()
                .uri("/entregas/{id}", entregaId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    private List<RutaDTO> obtenerRutas(String estado) {
        try {
            List<RutaDTO> rutas = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/rutas")
                            .queryParamIfPresent("estado", Optional.ofNullable(estado))
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<RutaDTO>>() {});
            return rutas != null ? rutas : Collections.emptyList();
        } catch (RestClientException e) {
            System.err.println("Error al obtener rutas: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<DonacionAEntregarDTO> obtenerPendientes() {
        try {
            List<DonacionAEntregarDTO> pendientes = restClient.get()
                    .uri("/donaciones")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonacionAEntregarDTO>>() {});
            return pendientes != null ? pendientes : Collections.emptyList();
        } catch (RestClientException e) {
            System.err.println("Error al obtener donaciones pendientes: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<EntregaDTO> entregasDe(RutaDTO ruta) {
        return ruta.entregas() != null ? ruta.entregas() : Collections.emptyList();
    }

    private long paradasAntes(RutaDTO ruta, EntregaDTO entrega) {
        return entregasDe(ruta).stream()
                .filter(e -> e.estaEnTraslado() && e.orden() < entrega.orden())
                .count();
    }

    private int avancePorcentaje(RutaDTO ruta) {
        List<EntregaDTO> entregas = entregasDe(ruta);
        if (entregas.isEmpty()) return 0;
        long entregadas = entregas.stream().filter(e -> "ENTREGADA".equals(e.estado())).count();
        return (int) Math.round(100.0 * entregadas / entregas.size());
    }
}
