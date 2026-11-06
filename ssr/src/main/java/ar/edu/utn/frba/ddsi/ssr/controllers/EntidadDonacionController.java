package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionDeEntidad;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionDeEntidad.Estado;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaDeEntidad;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.EntidadEnSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Estado de las donaciones asignadas a la entidad (pantalla P21, req. UI 11). Solo ENTIDAD (RolInterceptor en el
 * SSR; ENTIDAD o ADMIN en logística).
 *
 * <p>Todo sale de logística: las asignadas que esperan un camión ({@code GET /donaciones/entidades/{id}/pendientes}) y
 * las entregas de la entidad ({@code GET /entregas/entidades/{id}}). Filtro por estado con enlaces (la URL guarda el
 * filtro). Primero lo que está en curso; después lo terminado, lo más reciente primero.</p>
 */
@Controller
public class EntidadDonacionController {

    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de logística. Probá de nuevo en unos minutos.";

    private final EntidadEnSesion entidadEnSesion;
    private final LogisticaClient logisticaClient;

    public EntidadDonacionController(EntidadEnSesion entidadEnSesion, LogisticaClient logisticaClient) {
        this.entidadEnSesion = entidadEnSesion;
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/entidad/donaciones")
    public String listado(@RequestParam(name = "estado", required = false) String estado, HttpSession sesion, Model model) {
        Estado filtro = Arrays.stream(Estado.values()).filter(e -> e.name().equals(estado)).findFirst().orElse(null);
        model.addAttribute("filtro", filtro);
        model.addAttribute("estados", Estado.values());
        model.addAttribute("donaciones", List.of());
        try {
            EntidadRespuesta entidad = entidadEnSesion.entidad(sesion).orElse(null);
            if (entidad == null) {
                return "redirect:/entidad";
            }
            List<DonacionDeEntidad> todas = donacionesDe(entidad.id());
            Map<Estado, Long> cantidades = new EnumMap<>(Estado.class);
            for (Estado e : Estado.values()) {
                cantidades.put(e, todas.stream().filter(d -> d.estado() == e).count());
            }
            model.addAttribute("total", todas.size());
            model.addAttribute("cantidades", cantidades);
            model.addAttribute("donaciones", filtro == null ? todas : todas.stream().filter(d -> d.estado() == filtro).toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "entidad/donaciones";
    }

    /** Asignadas sin ruta + entregas, ordenadas: en curso (por estado) y después terminadas (más recientes primero). */
    private List<DonacionDeEntidad> donacionesDe(Long entidadId) {
        List<DonacionDeEntidad> donaciones = new ArrayList<>();
        logisticaClient.pendientesDeEntidad(entidadId).forEach(p -> donaciones.add(new DonacionDeEntidad(
                p.donacionId(), null, p.subcategoria(), p.cantidad(), Estado.ASIGNADA, null, null, null)));
        for (EntregaDeEntidad e : logisticaClient.entregasDeEntidad(entidadId)) {
            donaciones.add(new DonacionDeEntidad(
                    e.donacion() == null ? null : e.donacion().donacionId(),
                    e.id(),
                    e.donacion() == null ? "Donación" : e.donacion().subcategoria(),
                    e.donacion() == null ? 0 : e.donacion().cantidad(),
                    estadoDe(e.estado()),
                    e.patenteCamion(),
                    e.fechaEntrega(),
                    e.justificacionFallo()));
        }
        return donaciones.stream()
                .sorted(Comparator.comparingInt((DonacionDeEntidad d) -> prioridad(d.estado()))
                        .thenComparing(DonacionDeEntidad::fechaEntrega, Comparator.nullsLast(Comparator.<LocalDateTime>reverseOrder()))
                        .thenComparing(DonacionDeEntidad::donacionId, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private static Estado estadoDe(EstadoEntrega estado) {
        if (estado == null) return Estado.LISTA_PARA_ENTREGAR;
        return switch (estado) {
            case PENDIENTE -> Estado.LISTA_PARA_ENTREGAR;
            case EN_TRASLADO -> Estado.EN_TRASLADO;
            case ENTREGADA -> Estado.ENTREGADA;
            case NO_RECIBIDA -> Estado.NO_RECIBIDA;
        };
    }

    /** Lo que requiere atención primero: en traslado, lista, asignada; después lo terminado. */
    private static int prioridad(Estado estado) {
        return switch (estado) {
            case EN_TRASLADO -> 0;
            case LISTA_PARA_ENTREGAR -> 1;
            case ASIGNADA -> 2;
            case NO_RECIBIDA, ENTREGADA -> 3;
        };
    }
}
