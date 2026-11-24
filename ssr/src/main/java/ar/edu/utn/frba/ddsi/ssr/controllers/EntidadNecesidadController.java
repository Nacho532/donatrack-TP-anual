package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.CategoriasClient;
import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.Periodicidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import ar.edu.utn.frba.ddsi.ssr.dto.request.NecesidadForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.NecesidadResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.SubcategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.EntidadEnSesion;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Necesidades materiales de la entidad: alta, edición y baja (pantalla P20, req. UI 10). Solo ENTIDAD (RolInterceptor
 * en el SSR; en donaciones, la regla del token y el chequeo de que la entidad sea la de la cuenta).
 */
@Controller
@RequestMapping("/entidad/necesidades")
public class EntidadNecesidadController {

    private static final String VISTA = "entidad/necesidades";
    private static final String VISTA_FORM = "entidad/necesidad-form";
    private static final String LISTADO = "redirect:/entidad/necesidades";
    private static final String FORM = "form";
    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    /** Subcategorías agrupadas por categoría, para un select con optgroup (sin JavaScript). */
    public record GrupoSubcategorias(String categoria, List<SubcategoriaRespuesta> subcategorias) {}

    private final EntidadEnSesion entidadEnSesion;
    private final EntidadesClient entidadesClient;
    private final CategoriasClient categoriasClient;

    public EntidadNecesidadController(EntidadEnSesion entidadEnSesion, EntidadesClient entidadesClient,
                                      CategoriasClient categoriasClient) {
        this.entidadEnSesion = entidadEnSesion;
        this.entidadesClient = entidadesClient;
        this.categoriasClient = categoriasClient;
    }

    /** Las activas primero; dentro de cada grupo, las más recientes primero. */
    @GetMapping
    public String listado(HttpSession sesion, Model model, RedirectAttributes redirect) {
        model.addAttribute("necesidades", List.of());
        try {
            EntidadRespuesta entidad = entidad(sesion);
            if (entidad == null) return "redirect:/entidad";
            model.addAttribute("entidad", entidad);
            model.addAttribute("necesidades", entidadesClient.listarNecesidades(entidad.id()).stream()
                    .sorted(Comparator.comparing((NecesidadResumen n) -> !n.activa())
                            .thenComparing(NecesidadResumen::id, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return VISTA;
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        return mostrarFormulario(model, new NecesidadForm(), null);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute(FORM) NecesidadForm form, BindingResult validacion,
                        HttpSession sesion, Model model, RedirectAttributes redirect) {
        validarFecha(form, validacion);
        if (validacion.hasErrors()) {
            return mostrarFormulario(model, form, null);
        }
        try {
            EntidadRespuesta entidad = entidad(sesion);
            if (entidad == null) return "redirect:/entidad";
            entidadesClient.crearNecesidad(entidad.id(), form.aRequest());
            redirect.addFlashAttribute("exito", "Necesidad cargada. Se tiene en cuenta en la próxima asignación de donaciones.");
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return mostrarFormulario(model, form, null);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession sesion, Model model, RedirectAttributes redirect) {
        try {
            EntidadRespuesta entidad = entidad(sesion);
            if (entidad == null) return "redirect:/entidad";
            return mostrarFormulario(model, NecesidadForm.desde(entidadesClient.obtenerNecesidad(entidad.id(), id)), id);
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute(FORM) NecesidadForm form, BindingResult validacion,
                             HttpSession sesion, Model model, RedirectAttributes redirect) {
        validarFecha(form, validacion);
        if (validacion.hasErrors()) {
            return mostrarFormulario(model, form, id);
        }
        try {
            EntidadRespuesta entidad = entidad(sesion);
            if (entidad == null) return "redirect:/entidad";
            entidadesClient.actualizarNecesidad(entidad.id(), id, form.aRequest());
            redirect.addFlashAttribute("exito", "Necesidad actualizada.");
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return mostrarFormulario(model, form, id);
    }

    /** Baja con confirmación. Donaciones la rechaza (409) si ya tiene donaciones asignadas. */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession sesion, RedirectAttributes redirect) {
        try {
            EntidadRespuesta entidad = entidad(sesion);
            if (entidad == null) return "redirect:/entidad";
            entidadesClient.eliminarNecesidad(entidad.id(), id);
            redirect.addFlashAttribute("exito", "Necesidad eliminada.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    // ------------------------------------------------------------------ auxiliares

    private EntidadRespuesta entidad(HttpSession sesion) {
        return entidadEnSesion.entidad(sesion).orElse(null);
    }

    /** La fecha límite de una extraordinaria no puede haber pasado; una recurrente tiene que decir cada cuánto se renueva. */
    private static void validarFecha(NecesidadForm form, BindingResult validacion) {
        if (form.getTipo() == TipoNecesidad.RECURRENTE && form.getPeriodicidad() == null) {
            validacion.rejectValue("periodicidad", "requerida", "Elegí si se renueva cada semana o cada mes.");
        }
        if (form.getTipo() == TipoNecesidad.EXTRAORDINARIA && form.getFechaLimite() != null
                && form.getFechaLimite().isBefore(LocalDate.now(ARGENTINA))) {
            validacion.rejectValue("fechaLimite", "pasada", "La fecha límite no puede ser anterior a hoy.");
        }
    }

    private String mostrarFormulario(Model model, NecesidadForm form, Long id) {
        model.addAttribute(FORM, form);
        model.addAttribute("necesidadId", id);
        model.addAttribute("unidades", UnidadMedida.values());
        model.addAttribute("tipos", TipoNecesidad.values());
        model.addAttribute("periodicidades", Periodicidad.values());
        try {
            List<GrupoSubcategorias> grupos = new ArrayList<>();
            for (CategoriaRespuesta c : categoriasClient.listarCategorias()) {
                List<SubcategoriaRespuesta> subs = categoriasClient.listarSubcategorias(c.id());
                if (!subs.isEmpty()) grupos.add(new GrupoSubcategorias(c.nombre(), subs));
            }
            model.addAttribute("grupos", grupos);
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("grupos", List.of());
            model.addAttribute("error", "No pudimos cargar las categorías de bienes. Probá de nuevo en unos minutos.");
        }
        return VISTA_FORM;
    }
}
