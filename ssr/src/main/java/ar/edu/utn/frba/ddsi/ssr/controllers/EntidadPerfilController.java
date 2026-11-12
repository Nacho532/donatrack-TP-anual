package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.PerfilEntidadForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Mi perfil de la entidad beneficiaria (pantalla P18, E1 Gestión de entidades): razón social, dirección, teléfono y
 * representantes (a sus emails llegan los avisos de la entidad). Solo ENTIDAD; donaciones toma la entidad del token
 * ({@code /entidades-beneficiarias/mi-entidad}), así no se puede editar otra. La ubicación en el mapa la carga la
 * persona administradora (P34). PRG: al guardar vuelve al formulario con un aviso.
 */
@Controller
@RequestMapping("/entidad/perfil")
public class EntidadPerfilController {

    private static final String VISTA = "entidad/perfil";
    private static final String FORM = "form";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    private final EntidadesClient entidadesClient;

    public EntidadPerfilController(EntidadesClient entidadesClient) {
        this.entidadesClient = entidadesClient;
    }

    @GetMapping
    public String perfil(Model model, RedirectAttributes redirect) {
        try {
            EntidadRespuesta entidad = entidadesClient.miEntidad().orElse(null);
            if (entidad == null) {
                return "redirect:/entidad";
            }
            return mostrar(model, entidad, PerfilEntidadForm.desde(entidad));
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return "redirect:/entidad";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute(FORM) PerfilEntidadForm form, BindingResult validacion,
                          Model model, RedirectAttributes redirect) {
        EntidadRespuesta entidad;
        try {
            entidad = entidadesClient.miEntidad().orElse(null);
            if (entidad == null) {
                return "redirect:/entidad";
            }
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/entidad";
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
            return "redirect:/entidad";
        }
        form.validar(validacion);
        if (validacion.hasErrors()) {
            form.completarFilas();
            return mostrar(model, entidad, form);
        }
        try {
            EntidadRespuesta actualizada = entidadesClient.actualizarMiEntidad(form.aRequest());
            boolean sinUbicacion = entidad.tieneUbicacion() && actualizada != null && !actualizada.tieneUbicacion();
            redirect.addFlashAttribute("exito", sinUbicacion
                    ? "Guardamos los cambios. Como cambiaste la dirección, la administración va a volver a ubicar la entidad en el mapa."
                    : "Guardamos los cambios del perfil.");
            return "redirect:/entidad/perfil";
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        form.completarFilas();
        return mostrar(model, entidad, form);
    }

    private String mostrar(Model model, EntidadRespuesta entidad, PerfilEntidadForm form) {
        model.addAttribute("entidad", entidad);
        model.addAttribute(FORM, form);
        return VISTA;
    }
}
