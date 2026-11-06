package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaDeEntidad;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.EntidadEnSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Panel de la entidad beneficiaria (pantalla P19, req. UI 10–14). Solo ENTIDAD (RolInterceptor).
 *
 * <p>Resume lo que tiene en curso: necesidades activas, donaciones asignadas que esperan un camión, entregas
 * planificadas, en camino (que tiene que confirmar al recibirlas) y recibidas. Cada número se pide por separado:
 * si donaciones o logística no responden, solo esos quedan en "—".</p>
 */
@Controller
public class EntidadController {

    /** Una necesidad sigue activa mientras no se satisfizo ni se cerró. */
    private static final Set<String> NECESIDAD_ACTIVA = Set.of("ABIERTA", "PARCIALMENTE_SATISFECHA", "PENDIENTE");

    private final EntidadEnSesion entidadEnSesion;
    private final EntidadesClient entidadesClient;
    private final LogisticaClient logisticaClient;

    public EntidadController(EntidadEnSesion entidadEnSesion, EntidadesClient entidadesClient, LogisticaClient logisticaClient) {
        this.entidadEnSesion = entidadEnSesion;
        this.entidadesClient = entidadesClient;
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/entidad")
    public String inicio(HttpSession sesion, Model model) {
        Optional<EntidadRespuesta> entidad;
        try {
            entidad = entidadEnSesion.entidad(sesion);
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos cargar los datos de tu entidad. Probá de nuevo en unos minutos.");
            return "entidad/inicio";
        }
        if (entidad.isEmpty()) {
            model.addAttribute("sinEntidad", true);
            return "entidad/inicio";
        }
        Long id = entidad.get().id();
        model.addAttribute("entidad", entidad.get());

        try {
            model.addAttribute("necesidadesActivas", entidadesClient.listarNecesidades(id).stream()
                    .filter(n -> NECESIDAD_ACTIVA.contains(n.estado())).count());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("sinDonaciones", true);
        }
        try {
            model.addAttribute("esperandoCamion", logisticaClient.pendientesDeEntidad(id).size());
            List<EntregaDeEntidad> entregas = logisticaClient.entregasDeEntidad(id);
            model.addAttribute("planificadas", contar(entregas, EstadoEntrega.PENDIENTE));
            model.addAttribute("enCamino", contar(entregas, EstadoEntrega.EN_TRASLADO));
            model.addAttribute("recibidas", contar(entregas, EstadoEntrega.ENTREGADA));
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("sinLogistica", true);
        }
        return "entidad/inicio";
    }

    private static long contar(List<EntregaDeEntidad> entregas, EstadoEntrega estado) {
        return entregas.stream().filter(e -> e.estado() == estado).count();
    }
}
