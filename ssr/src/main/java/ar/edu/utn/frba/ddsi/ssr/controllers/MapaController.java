package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaPublica;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PuntoMapa;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Mapa público de donaciones entregadas (pantalla P03, req. UI 2). Sin sesión.
 *
 * <p>El SSR junta las entregas realizadas (logística) con las entidades que las recibieron (donaciones) y arma un
 * listado por entidad. Ese listado se ve siempre (sin JavaScript, y para lectores de pantalla); con JavaScript,
 * static/js/mapa.js lo lee y dibuja un marcador por entidad con Leaflet (servido desde este servidor).</p>
 */
@Controller
public class MapaController {

    /** Tope de entregas que se piden a logística para el mapa (las más recientes). */
    private static final int MAX_ENTREGAS = 500;

    private final LogisticaClient logisticaClient;
    private final EntidadesClient entidadesClient;

    public MapaController(LogisticaClient logisticaClient, EntidadesClient entidadesClient) {
        this.logisticaClient = logisticaClient;
        this.entidadesClient = entidadesClient;
    }

    @GetMapping("/mapa")
    public String mapa(Model model) {
        try {
            List<EntregaPublica> entregas = logisticaClient.listarEntregasRealizadas(MAX_ENTREGAS);
            Map<Long, EntidadRespuesta> entidades = entidadesClient.listarEntidades().stream()
                    .collect(Collectors.toMap(EntidadRespuesta::id, Function.identity(), (a, b) -> a));

            // Una entrada por entidad que recibió algo; las entregas de entidades dadas de baja no se muestran
            Map<Long, List<EntregaPublica>> porEntidad = entregas.stream()
                    .filter(e -> e.entidadBeneficiariaId() != null && entidades.containsKey(e.entidadBeneficiariaId()))
                    .collect(Collectors.groupingBy(EntregaPublica::entidadBeneficiariaId));
            List<PuntoMapa> puntos = porEntidad.entrySet().stream()
                    .map(e -> new PuntoMapa(entidades.get(e.getKey()), e.getValue()))
                    .sorted(Comparator.comparing(p -> p.entidad().razonSocial(), Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();

            model.addAttribute("puntos", puntos);
            model.addAttribute("totalEntregas", puntos.stream().mapToInt(p -> p.entregas().size()).sum());
            model.addAttribute("sinUbicacion", puntos.stream().filter(p -> !p.tieneUbicacion()).count());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos cargar las entregas. Probá de nuevo en unos minutos.");
            model.addAttribute("puntos", List.of());
        }
        return "publico/mapa";
    }
}
