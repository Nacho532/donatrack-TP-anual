package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoCamion;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CamionForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CamionRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Gestión de camiones (pantalla P29, req. UI 18). Solo ADMIN (RolInterceptor en el SSR y TokenInterceptor en logística).
 *
 * <p>Listado con filtro por estado, alta y edición en un formulario propio, y acciones (cambiar estado, eliminar)
 * como POST que vuelven al listado con un aviso (Post/Redirect/Get). El estado "En ruta" lo maneja el sistema:
 * a un camión en ruta no se le ofrece cambiar el estado ni eliminarlo.</p>
 */
@Controller
@RequestMapping("/admin/camiones")
public class AdminCamionController {

    private static final String VISTA = "admin/camiones";
    private static final String VISTA_FORM = "admin/camion-form";
    private static final String LISTADO = "redirect:/admin/camiones";
    private static final String FORM = "form";
    private static final String EXITO = "exito";
    private static final String ERROR = "error";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de logística. Probá de nuevo en unos minutos.";

    private final LogisticaClient logisticaClient;

    public AdminCamionController(LogisticaClient logisticaClient) {
        this.logisticaClient = logisticaClient;
    }

    /** Se piden todos una vez: así se muestra cuántos hay en cada estado y se filtra sin otra llamada. */
    @GetMapping
    public String listado(@RequestParam(name = "estado", required = false) String estado, Model model) {
        EstadoCamion filtro = Arrays.stream(EstadoCamion.values())
                .filter(e -> e.name().equals(estado))
                .findFirst().orElse(null);
        model.addAttribute("filtro", filtro);
        model.addAttribute("estados", EstadoCamion.values());
        try {
            List<CamionRespuesta> camiones = logisticaClient.listarCamiones();
            Map<EstadoCamion, Long> cantidades = new EnumMap<>(EstadoCamion.class);
            for (EstadoCamion e : EstadoCamion.values()) {
                cantidades.put(e, camiones.stream().filter(c -> c.estado() == e).count());
            }
            model.addAttribute("total", camiones.size());
            model.addAttribute("cantidades", cantidades);
            model.addAttribute("camiones", filtro == null ? camiones
                    : camiones.stream().filter(c -> c.estado() == filtro).toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute(ERROR, e.getMessage());
            model.addAttribute("camiones", List.of());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute(ERROR, SIN_SERVICIO);
            model.addAttribute("camiones", List.of());
        }
        return VISTA;
    }

    // ------------------------------------------------------------------ alta y edición

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return mostrarFormulario(model, new CamionForm(), null);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute(FORM) CamionForm form, BindingResult validacion,
                        Model model, RedirectAttributes redirect) {
        if (validacion.hasErrors()) {
            return mostrarFormulario(model, form, null);
        }
        try {
            CamionRespuesta creado = logisticaClient.crearCamion(form.aRequest());
            redirect.addFlashAttribute(EXITO, "Camión " + creado.patente() + " agregado. Queda disponible para planificar rutas.");
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            model.addAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute(ERROR, SIN_SERVICIO);
        }
        return mostrarFormulario(model, form, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable String id, Model model, RedirectAttributes redirect) {
        try {
            return mostrarFormulario(model, CamionForm.desde(logisticaClient.obtenerCamion(id)), id);
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute(ERROR, SIN_SERVICIO);
        }
        return LISTADO;
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable String id, @Valid @ModelAttribute(FORM) CamionForm form,
                             BindingResult validacion, Model model, RedirectAttributes redirect) {
        if (validacion.hasErrors()) {
            return mostrarFormulario(model, form, id);
        }
        try {
            CamionRespuesta actualizado = logisticaClient.actualizarCamion(id, form.aRequest());
            redirect.addFlashAttribute(EXITO, "Camión " + actualizado.patente() + " actualizado.");
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            model.addAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute(ERROR, SIN_SERVICIO);
        }
        return mostrarFormulario(model, form, id);
    }

    // ------------------------------------------------------------------ acciones del listado

    /** Solo "fuera de servicio" o "disponible" (reactivar); logística rechaza el resto con su motivo. */
    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable String id, @RequestParam("estado") EstadoCamion estado,
                                @RequestParam(name = "volverA", required = false) String volverA,
                                RedirectAttributes redirect) {
        try {
            CamionRespuesta camion = logisticaClient.cambiarEstadoCamion(id, estado);
            redirect.addFlashAttribute(EXITO, estado == EstadoCamion.FUERA_DE_SERVICIO
                    ? "Camión " + camion.patente() + " fuera de servicio: no se usa para nuevas rutas."
                    : "Camión " + camion.patente() + " disponible otra vez.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute(ERROR, SIN_SERVICIO);
        }
        return volverAlListado(volverA, redirect);
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable String id, @RequestParam("patente") String patente,
                           @RequestParam(name = "volverA", required = false) String volverA,
                           RedirectAttributes redirect) {
        try {
            logisticaClient.eliminarCamion(id);
            redirect.addFlashAttribute(EXITO, "Camión " + patente + " eliminado.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute(ERROR, SIN_SERVICIO);
        }
        return volverAlListado(volverA, redirect);
    }

    // ------------------------------------------------------------------ auxiliares

    private static String mostrarFormulario(Model model, CamionForm form, String id) {
        model.addAttribute(FORM, form);
        model.addAttribute("camionId", id);
        return VISTA_FORM;
    }

    /** Vuelve al listado con el mismo filtro que tenía (solo si es un estado válido). */
    private static String volverAlListado(String volverA, RedirectAttributes redirect) {
        Arrays.stream(EstadoCamion.values())
                .filter(e -> e.name().equals(volverA))
                .findFirst()
                .ifPresent(e -> redirect.addAttribute("estado", e.name()));
        return LISTADO;
    }
}
