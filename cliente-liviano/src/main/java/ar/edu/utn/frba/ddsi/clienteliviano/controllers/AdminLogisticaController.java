package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.CamionDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.CamionForm;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RutaParaIniciarDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.AdminLogisticaService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/logistica")
public class AdminLogisticaController {

    private final AdminLogisticaService adminLogisticaService;
    private final LogisticaClientService logisticaClientService;

    public AdminLogisticaController(AdminLogisticaService adminLogisticaService, LogisticaClientService logisticaClientService) {
        this.adminLogisticaService = adminLogisticaService;
        this.logisticaClientService = logisticaClientService;
    }

    @GetMapping
    public String panel(Model model) {
        model.addAttribute("camiones", adminLogisticaService.obtenerPanelCamiones());
        return "admin/logistica";
    }
    @GetMapping("/camiones/nuevo")
    public String nuevoCamion(Model model) {
        if (!model.containsAttribute("camionForm")) {
            model.addAttribute("camionForm", new CamionForm());
        }
        model.addAttribute("modo", "alta");
        return "admin/camion-form";
    }

    @PostMapping("/camiones")
    public String crearCamion(CamionForm form, RedirectAttributes redirectAttributes) {
        String error = form.validar();
        if (error != null) {
            return volverAlFormulario("/admin/logistica/camiones/nuevo", form, error, redirectAttributes);
        }
        try {
            logisticaClientService.crearCamion(form.toRequest());
        } catch (RestClientException e) {
            return volverAlFormulario("/admin/logistica/camiones/nuevo", form,
                    mensajeDelServicio(e, "No se pudo registrar el camión. Intentá nuevamente."), redirectAttributes);
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Camión registrado. Ya está disponible para la próxima planificación.");
        return "redirect:/admin/logistica";
    }

    @GetMapping("/camiones/{id}/editar")
    public String editarCamion(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        CamionDTO camion = logisticaClientService.obtenerCamion(id);
        if (camion == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "El camión no existe o no se pudo cargar.");
            return "redirect:/admin/logistica";
        }
        if (!model.containsAttribute("camionForm")) {
            model.addAttribute("camionForm", CamionForm.desde(camion));
        }
        model.addAttribute("camion", camion);
        model.addAttribute("modo", "edicion");
        return "admin/camion-form";
    }

    @PostMapping("/camiones/{id}")
    public String actualizarCamion(@PathVariable String id, CamionForm form, RedirectAttributes redirectAttributes) {
        String error = form.validar();
        if (error != null) {
            return volverAlFormulario("/admin/logistica/camiones/{id}/editar", form, error, redirectAttributes);
        }
        try {
            logisticaClientService.actualizarCamion(id, form.toRequest());
        } catch (RestClientException e) {
            return volverAlFormulario("/admin/logistica/camiones/{id}/editar", form,
                    mensajeDelServicio(e, "No se pudieron guardar los cambios."), redirectAttributes);
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Cambios guardados.");
        return "redirect:/admin/logistica";
    }

    @PostMapping("/camiones/{id}/estado")
    public String cambiarEstadoCamion(@PathVariable String id, @RequestParam String estado,
                                      RedirectAttributes redirectAttributes) {
        try {
            logisticaClientService.cambiarEstadoCamion(id, estado);
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError", mensajeDelServicio(e, "No se pudo cambiar el estado."));
            return "redirect:/admin/logistica/camiones/{id}/editar";
        }
        redirectAttributes.addFlashAttribute("mensajeExito",
                "FUERA_DE_SERVICIO".equals(estado) ? "Camión retirado de servicio." : "Camión reactivado.");
        return "redirect:/admin/logistica";
    }

    @PostMapping("/camiones/{id}/eliminar")
    public String eliminarCamion(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            logisticaClientService.eliminarCamion(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Camión eliminado.");
            return "redirect:/admin/logistica";
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError", mensajeDelServicio(e,
                    "No se pudo eliminar el camión."));
            return "redirect:/admin/logistica/camiones/{id}/editar";
        }
    }

    private String volverAlFormulario(String url, CamionForm form, String error, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("camionForm", form);
        redirectAttributes.addFlashAttribute("mensajeError", error);
        return "redirect:" + url;
    }


    private String mensajeDelServicio(RestClientException e, String porDefecto) {
        if (e instanceof RestClientResponseException respuesta && respuesta.getStatusCode().is4xxClientError()) {
            String cuerpo = respuesta.getResponseBodyAsString();
            if (!cuerpo.isBlank() && cuerpo.length() < 300) {
                return cuerpo;
            }
        }
        return porDefecto;
    }
    @PostMapping("/planificar")
    public String planificar(RedirectAttributes redirectAttributes) {
        try {
            if (logisticaClientService.solicitarPlanificacion()) {
                redirectAttributes.addFlashAttribute("mensajeExito",
                        "Planificación solicitada. Las rutas van a aparecer acá cuando responda el planificador; recargá en unos minutos.");
            } else {
                redirectAttributes.addFlashAttribute("mensajeError",
                        "No hay donaciones pendientes o camiones disponibles para planificar.");
            }
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo solicitar la planificación. Intentá nuevamente.");
        }
        return "redirect:/admin/logistica";
    }
    @GetMapping("/rutas/{id}/iniciar")
    public String iniciarRuta(@PathVariable String id, Model model, RedirectAttributes redirectAttributes) {
        RutaParaIniciarDTO ruta = adminLogisticaService.obtenerRutaParaIniciar(id);
        if (ruta == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "La ruta no existe o no se pudo cargar.");
            return "redirect:/admin/logistica";
        }
        if (!"PLANIFICADA".equals(ruta.estado())) {
            redirectAttributes.addFlashAttribute("mensajeError", "Esa ruta ya fue iniciada o finalizada.");
            return "redirect:/admin/logistica";
        }
        model.addAttribute("ruta", ruta);
        return "admin/iniciar-ruta";
    }
    @PostMapping("/rutas/{id}/iniciar")
    public String confirmarInicio(@PathVariable String id, @RequestParam(required = false) String chofer,
                                  RedirectAttributes redirectAttributes) {
        if (chofer == null || chofer.isBlank()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Indicá el nombre del chofer.");
            return "redirect:/admin/logistica/rutas/{id}/iniciar";
        }
        try {
            logisticaClientService.iniciarRuta(id, chofer.trim());
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError", mensajeDelServicio(e, "No se pudo iniciar el recorrido."));
            return "redirect:/admin/logistica/rutas/{id}/iniciar";
        }
        redirectAttributes.addFlashAttribute("mensajeExito",
                "Recorrido iniciado. Se avisó a las entidades y donantes con el link de seguimiento.");
        return "redirect:/admin/logistica";
    }

    @PostMapping("/rutas/{id}/finalizar")
    public String finalizarRuta(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            logisticaClientService.finalizarRuta(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Recorrido finalizado. El camión vuelve a estar disponible.");
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError", mensajeDelServicio(e, "No se pudo finalizar el recorrido."));
        }
        return "redirect:/admin/logistica";
    }
    @GetMapping("/tracking")
    public String tracking(Model model) {
        model.addAttribute("camiones", logisticaClientService.obtenerTodasLasRutasActivas());
        return "admin/tracking";
    }

}
