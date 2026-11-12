package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.dto.response.RutaDetalle;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CuentaInterna;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.RolInterno;
import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoRuta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RutaResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rutas, entregas y revisión de entregas fallidas (pantalla P30, Entrega 3). Solo ADMIN (RolInterceptor en el SSR y
 * TokenInterceptor en logística).
 *
 * <p>Arriba, los casos a revisar: entregas que la entidad no recibió (se registra que la donación volvió al depósito,
 * con el motivo) y donaciones que el planificador no pudo asignar varias veces (se vuelven a planificar). Abajo, las
 * rutas con filtro por estado y su detalle. La planificación se puede pedir a demanda; normalmente la corre logística
 * de madrugada.</p>
 */
@Controller
@RequestMapping("/admin/rutas")
public class AdminRutaController {

    private static final String LISTADO = "redirect:/admin/rutas";
    private static final int MAX_MOTIVO = 255;
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de logística. Probá de nuevo en unos minutos.";

    private final LogisticaClient logisticaClient;
    private final EntidadesClient entidadesClient;
    private final AuthClient authClient;

    public AdminRutaController(LogisticaClient logisticaClient, EntidadesClient entidadesClient, AuthClient authClient) {
        this.logisticaClient = logisticaClient;
        this.entidadesClient = entidadesClient;
        this.authClient = authClient;
    }

    @GetMapping
    public String listado(@RequestParam(name = "estado", required = false) String estado,
                          @RequestParam(name = "chofer", required = false) String chofer, Model model) {
        EstadoRuta filtro = Arrays.stream(EstadoRuta.values()).filter(e -> e.name().equals(estado)).findFirst().orElse(null);
        model.addAttribute("filtro", filtro);
        model.addAttribute("estados", EstadoRuta.values());
        model.addAttribute("rutas", List.of());
        model.addAttribute("enRevision", List.of());
        model.addAttribute("entidades", Map.of());
        try {
            model.addAttribute("enRevision", logisticaClient.listarEnRevision());
            List<RutaResumen> rutas = logisticaClient.listarRutas().stream()
                    .filter(r -> chofer == null || chofer.equals(r.choferId()))
                    .sorted(Comparator.comparing(RutaResumen::fecha, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
            Map<EstadoRuta, Long> cantidades = new EnumMap<>(EstadoRuta.class);
            for (EstadoRuta e : EstadoRuta.values()) {
                cantidades.put(e, rutas.stream().filter(r -> r.estado() == e).count());
            }
            model.addAttribute("total", rutas.size());
            model.addAttribute("cantidades", cantidades);
            model.addAttribute("rutas", filtro == null ? rutas : rutas.stream().filter(r -> r.estado() == filtro).toList());
            model.addAttribute("entidades", nombresDeEntidades());
            model.addAttribute("choferFiltro", chofer == null ? null : rutas.stream().map(RutaResumen::choferNombre)
                    .filter(java.util.Objects::nonNull).findFirst().orElse("este chofer"));
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "admin/rutas";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable String id, Model model, RedirectAttributes redirect) {
        try {
            RutaDetalle ruta = logisticaClient.obtenerRuta(id);
            model.addAttribute("ruta", ruta);
            model.addAttribute("entidades", nombresDeEntidades());
            if (ruta.estado() == EstadoRuta.PLANIFICADA) {
                try {
                    model.addAttribute("choferes", authClient.cuentasInternas(RolInterno.CHOFER));
                } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
                    model.addAttribute("errorChoferes", "No pudimos traer la lista de choferes. Probá de nuevo en unos minutos.");
                }
            }
            return "admin/ruta";
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    /** Asigna, cambia o quita el chofer de una ruta planificada (F11). El nombre se toma de la cuenta en auth. */
    @PostMapping("/{id}/chofer")
    public String asignarChofer(@PathVariable String id, @RequestParam(name = "choferId", required = false) String choferId,
                                RedirectAttributes redirect) {
        try {
            String nombre = null;
            if (choferId != null && !choferId.isBlank()) {
                nombre = authClient.cuentasInternas(RolInterno.CHOFER).stream()
                        .filter(c -> c.id().toString().equals(choferId))
                        .map(CuentaInterna::nombreVisible)
                        .findFirst()
                        .orElseThrow(() -> new OperacionRechazadaException("El chofer elegido ya no existe."));
            }
            logisticaClient.asignarChofer(id, nombre == null ? null : choferId, nombre);
            redirect.addFlashAttribute("exito", nombre == null ? "La ruta quedó sin chofer." : "Ruta asignada a " + nombre + ".");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", "No pudimos asignar el chofer: un servicio no respondió.");
        }
        return "redirect:/admin/rutas/" + id;
    }

    /** Pide la planificación a demanda; el resultado llega después, cuando el planificador externo responde. */
    @PostMapping("/planificar")
    public String planificar(RedirectAttributes redirect) {
        try {
            redirect.addFlashAttribute("exito", logisticaClient.planificar());
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error",
                    "No se pudo pedir la planificación: logística o el planificador de rutas no respondieron.");
        }
        return LISTADO;
    }

    /** La entrega no se recibió y la donación volvió al depósito: queda disponible para asignarse de nuevo. */
    @PostMapping("/revision/{donacionId}/deposito")
    public String devolverAlDeposito(@PathVariable Long donacionId, @RequestParam(name = "motivo", required = false) String motivo,
                                     HttpServletRequest request, RedirectAttributes redirect) {
        String limpio = motivo == null ? "" : motivo.trim();
        if (limpio.isEmpty() || limpio.length() > MAX_MOTIVO) {
            redirect.addFlashAttribute("error", limpio.isEmpty()
                    ? "Indicá qué pasó con la donación N° " + donacionId + "."
                    : "El motivo puede tener hasta " + MAX_MOTIVO + " caracteres.");
            return LISTADO;
        }
        try {
            logisticaClient.devolverAlDeposito(donacionId, limpio, responsable(request));
            redirect.addFlashAttribute("exito", "Donación N° " + donacionId
                    + " de vuelta en el depósito: ya se puede asignar de nuevo.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    /** El planificador no pudo asignarla: vuelve a entrar en la próxima planificación. */
    @PostMapping("/revision/{donacionId}/replanificar")
    public String replanificar(@PathVariable Long donacionId, HttpServletRequest request, RedirectAttributes redirect) {
        try {
            logisticaClient.replanificar(donacionId, responsable(request));
            redirect.addFlashAttribute("exito", "Donación N° " + donacionId + " incluida otra vez en la próxima planificación.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    // ------------------------------------------------------------------ auxiliares

    /** Logística solo guarda el id de la entidad: el nombre lo da donaciones. Si no responde, se muestra el id. */
    private Map<Long, String> nombresDeEntidades() {
        Map<Long, String> nombres = new HashMap<>();
        try {
            for (EntidadRespuesta e : entidadesClient.listarEntidades()) {
                nombres.put(e.id(), e.razonSocial());
            }
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            // sin nombres: la pantalla muestra "Entidad N"
        }
        return nombres;
    }

    private static String responsable(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        SesionUsuario usuario = sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
        return usuario == null ? "administrador" : usuario.descripcion();
    }
}
