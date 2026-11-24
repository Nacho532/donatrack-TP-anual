package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionEnRuta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RutaDetalle;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RutaResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mi ruta del día (pantalla P36, E3 req. 3): el chofer ve las rutas que le asignó la administración, indica el inicio
 * del recorrido (las entregas pasan a En traslado y se avisa a entidades y donantes) y lo finaliza. Solo CHOFER
 * (RolInterceptor en el SSR; en logística, la regla del token y que la ruta sea suya).
 *
 * <p>Pensada para el celular: una columna, botones grandes y sin JavaScript para las acciones. El mapa de la ruta en
 * curso es una mejora progresiva (static/js/seguimiento.js, como en el dashboard). La ubicación la reporta el GPS del
 * camión ({@code POST /camiones/{id}/ubicaciones}), no el celular.</p>
 */
@Controller
@RequestMapping("/chofer")
public class ChoferController {

    private static final String INICIO = "redirect:/chofer";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de logística. Probá de nuevo en unos minutos.";

    private final LogisticaClient logisticaClient;
    private final EntidadesClient entidadesClient;

    public ChoferController(LogisticaClient logisticaClient, EntidadesClient entidadesClient) {
        this.logisticaClient = logisticaClient;
        this.entidadesClient = entidadesClient;
    }

    @GetMapping
    public String inicio(Model model) {
        List<RutaDetalle> enCurso = new ArrayList<>();
        List<RutaDetalle> proximas = new ArrayList<>();
        List<RutaResumen> terminadas = new ArrayList<>();
        model.addAttribute("flota", List.of());
        try {
            for (RutaResumen r : logisticaClient.misRutas()) {
                switch (r.estado()) {
                    case INICIADA -> enCurso.add(logisticaClient.obtenerRuta(r.id()));
                    case PLANIFICADA -> proximas.add(logisticaClient.obtenerRuta(r.id()));
                    default -> terminadas.add(r);
                }
            }
            if (!enCurso.isEmpty()) {
                model.addAttribute("flota", logisticaClient.misRutasActivas());
            }
            model.addAttribute("entidades", nombresDeEntidades());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        model.addAttribute("enCurso", enCurso);
        model.addAttribute("proximas", proximas);
        model.addAttribute("terminadas", terminadas);
        if (!model.containsAttribute("entidades")) {
            model.addAttribute("entidades", Map.of());
        }
        return "chofer/inicio";
    }

    /** Lo que pide el mapa cada 15 segundos (JSON), igual que /admin/flota pero solo con su ruta. */
    @GetMapping("/flota")
    @ResponseBody
    public List<CamionEnRuta> flota() {
        try {
            return logisticaClient.misRutasActivas();
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @PostMapping("/rutas/{id}/iniciar")
    public String iniciar(@PathVariable String id, RedirectAttributes redirect) {
        try {
            logisticaClient.iniciarRuta(id);
            redirect.addFlashAttribute("exito", "¡Buen viaje! Avisamos a las entidades y a los donantes que sus donaciones están en camino.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return INICIO;
    }

    @PostMapping("/rutas/{id}/finalizar")
    public String finalizar(@PathVariable String id, RedirectAttributes redirect) {
        try {
            logisticaClient.finalizarRuta(id);
            redirect.addFlashAttribute("exito", "Ruta finalizada. El camión queda disponible. ¡Gracias!");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return INICIO;
    }

    /**
     * El camión llegó pero la entrega no se pudo hacer (por ejemplo, la sede estaba cerrada): el chofer lo registra con
     * el motivo. Logística la deja No recibida, donaciones pasa la donación a Entrega fallida, notificaciones avisa a la
     * entidad, al donante y a las administradoras, y la donación queda para revisión en P30 (volver al depósito).
     */
    @PostMapping("/entregas/{id}/no-entregada")
    public String noEntregada(@PathVariable String id, @RequestParam(name = "motivo", required = false) String motivo,
                              RedirectAttributes redirect) {
        String texto = motivo == null ? "" : motivo.strip();
        if (texto.isEmpty() || texto.length() > 500) {
            redirect.addFlashAttribute("error", "Escribí por qué no se pudo entregar (hasta 500 caracteres).");
            return INICIO;
        }
        try {
            logisticaClient.informarNoRecibida(id, texto, "Chofer");
            redirect.addFlashAttribute("exito", "Registramos que la entrega no se pudo realizar. Avisamos a la entidad, al donante y a la administración.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return INICIO;
    }

    /** Logística solo guarda el id de la entidad: el nombre lo da donaciones. Si no responde, se muestra la dirección. */
    private Map<Long, String> nombresDeEntidades() {
        Map<Long, String> nombres = new HashMap<>();
        try {
            for (EntidadRespuesta e : entidadesClient.listarEntidades()) {
                nombres.put(e.id(), e.razonSocial());
            }
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            // sin nombres
        }
        return nombres;
    }
}
