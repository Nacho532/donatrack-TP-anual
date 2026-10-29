package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.EntidadForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RepresentanteForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Gestión de entidades beneficiarias (pantalla P34). Solo ADMIN (RolInterceptor en el SSR y TokenInterceptor en
 * donaciones). El alta la hace cada entidad con el registro público; acá se editan sus datos, representantes y
 * ubicación (para el mapa y las rutas), se consultan sus necesidades y se la da de baja.
 *
 * <p>La baja se orquesta en el SSR, como el registro: donaciones borra el perfil (rechaza la baja si la entidad
 * tiene donaciones asignadas) y devuelve el id de su cuenta, y auth borra la cuenta para quitarle el acceso.</p>
 */
@Controller
@RequestMapping("/admin/entidades")
public class AdminEntidadController {

    private static final Logger log = LoggerFactory.getLogger(AdminEntidadController.class);

    private static final String VISTA = "admin/entidades";
    private static final String VISTA_FORM = "admin/entidad-form";
    private static final String LISTADO = "redirect:/admin/entidades";
    private static final String FORM = "form";
    private static final String EXITO = "exito";
    private static final String ERROR = "error";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final EntidadesClient entidadesClient;
    private final AuthClient authClient;

    public AdminEntidadController(EntidadesClient entidadesClient, AuthClient authClient) {
        this.entidadesClient = entidadesClient;
        this.authClient = authClient;
    }

    /** Listado con búsqueda por razón social o dirección y filtro "sin ubicación" (se resuelven en el SSR). */
    @GetMapping
    public String listado(@RequestParam(name = "q", required = false) String termino,
                          @RequestParam(name = "sinUbicacion", defaultValue = "false") boolean sinUbicacion,
                          Model model) {
        String q = termino == null ? "" : termino.trim();
        model.addAttribute("q", q);
        model.addAttribute("sinUbicacion", sinUbicacion);
        try {
            List<EntidadRespuesta> entidades = entidadesClient.listarEntidades();
            model.addAttribute("total", entidades.size());
            model.addAttribute("totalSinUbicacion", entidades.stream().filter(e -> !e.tieneUbicacion()).count());
            String buscado = q.toLowerCase(Locale.ROOT);
            model.addAttribute("entidades", entidades.stream()
                    .filter(e -> !sinUbicacion || !e.tieneUbicacion())
                    .filter(e -> buscado.isEmpty() || contiene(e.razonSocial(), buscado) || contiene(e.direccion(), buscado))
                    .toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute(ERROR, e.getMessage());
            model.addAttribute("entidades", List.of());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute(ERROR, SIN_SERVICIO);
            model.addAttribute("entidades", List.of());
        }
        return VISTA;
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            EntidadRespuesta entidad = entidadesClient.obtenerEntidad(id);
            model.addAttribute("entidad", entidad);
            return mostrarFormulario(model, id, EntidadForm.desde(entidad));
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute(ERROR, SIN_SERVICIO);
        }
        return LISTADO;
    }

    /** accion=agregar suma una fila de representante; accion=guardar valida y actualiza. */
    @PostMapping("/{id}")
    public String guardar(@PathVariable Long id, @Valid @ModelAttribute(FORM) EntidadForm form, BindingResult validacion,
                          @RequestParam(name = "accion", defaultValue = "guardar") String accion,
                          Model model, RedirectAttributes redirect) {
        if ("agregar".equals(accion)) {
            form.agregarFila();
            return mostrarFormulario(model, id, form);
        }

        form.quitarFilasVacias();
        validarRepresentantes(form, validacion);
        if (form.getRepresentantes().isEmpty()) {
            form.agregarFila();
        }
        if (validacion.hasErrors()) {
            return mostrarFormulario(model, id, form);
        }
        try {
            EntidadRespuesta actualizada = entidadesClient.actualizarEntidad(id, form.aRequest());
            redirect.addFlashAttribute(EXITO, "Datos de " + actualizada.razonSocial() + " actualizados."
                    + (actualizada.tieneUbicacion() ? "" : " Todavía no tiene ubicación: no va a aparecer en el mapa."));
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            model.addAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute(ERROR, SIN_SERVICIO);
        }
        return mostrarFormulario(model, id, form);
    }

    /** Baja: primero el perfil en donaciones (que decide si se puede) y después la cuenta en auth. */
    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id, @RequestParam("razonSocial") String razonSocial,
                            RedirectAttributes redirect) {
        EntidadesClient.EntidadEliminada eliminada;
        try {
            eliminada = entidadesClient.eliminarEntidad(id);
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute(ERROR, e.getMessage());
            return "redirect:/admin/entidades/" + id;
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute(ERROR, SIN_SERVICIO);
            return "redirect:/admin/entidades/" + id;
        }

        if (eliminada != null && eliminada.usuarioId() != null) {
            try {
                authClient.eliminarUsuario(eliminada.usuarioId());
            } catch (ServicioNoDisponibleException e) {
                // El perfil ya no existe: sin perfil la cuenta no tiene a qué acceder, pero conviene borrarla a mano
                log.error("Se dio de baja la entidad {} pero no se pudo borrar su cuenta {}", id, eliminada.usuarioId(), e);
                redirect.addFlashAttribute(ERROR, "Se dio de baja " + razonSocial + ", pero no pudimos quitarle el acceso"
                        + " (el servicio de autenticación no respondió). Avisá al equipo técnico para borrar su cuenta.");
                return LISTADO;
            }
        }
        redirect.addFlashAttribute(EXITO, razonSocial + " se dio de baja junto con sus necesidades"
                + (eliminada != null && eliminada.usuarioId() != null ? " y su acceso." : "."));
        return LISTADO;
    }

    // ------------------------------------------------------------------ auxiliares

    /** Al menos un representante (a su email llegan los avisos); cada fila cargada, con nombre y email válido. */
    private static void validarRepresentantes(EntidadForm form, BindingResult validacion) {
        if (form.getRepresentantes().isEmpty()) {
            validacion.rejectValue("representantes", "requerido",
                    "Cargá al menos un representante: a su email llegan los avisos de la entidad.");
            return;
        }
        for (int i = 0; i < form.getRepresentantes().size(); i++) {
            RepresentanteForm r = form.getRepresentantes().get(i);
            String fila = "representantes[" + i + "].";
            if (r.getNombre() == null || r.getNombre().isBlank()) {
                validacion.rejectValue(fila + "nombre", "requerido", "Ingresá el nombre.");
            }
            if (r.getCorreoElectronico() == null || !EMAIL.matcher(r.getCorreoElectronico().trim()).matches()) {
                validacion.rejectValue(fila + "correoElectronico", "requerido", "Ingresá un email válido.");
            }
        }
    }

    /** Arma la vista de edición: si no vino la entidad (POST con errores), la busca para mostrar sus necesidades. */
    private String mostrarFormulario(Model model, Long id, EntidadForm form) {
        model.addAttribute(FORM, form);
        model.addAttribute("entidadId", id);
        try {
            if (!model.containsAttribute("entidad")) {
                model.addAttribute("entidad", entidadesClient.obtenerEntidad(id));
            }
            model.addAttribute("necesidades", entidadesClient.listarNecesidades(id));
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("necesidades", List.of());
        }
        return VISTA_FORM;
    }

    private static boolean contiene(String texto, String buscado) {
        return texto != null && texto.toLowerCase(Locale.ROOT).contains(buscado);
    }
}
