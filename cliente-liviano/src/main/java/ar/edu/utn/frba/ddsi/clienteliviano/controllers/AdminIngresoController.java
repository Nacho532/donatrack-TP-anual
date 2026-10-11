package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionesCreadasDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonanteDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.IngresoForm;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonanteClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ingreso")
public class AdminIngresoController {

    private final DonanteClientService donanteClientService;
    private final DonacionClientService donacionClientService;
    private final EntidadClientService entidadClientService;

    public AdminIngresoController(DonanteClientService donanteClientService,
                                  DonacionClientService donacionClientService,
                                  EntidadClientService entidadClientService) {
        this.donanteClientService = donanteClientService;
        this.donacionClientService = donacionClientService;
        this.entidadClientService = entidadClientService;
    }

    @GetMapping
    public String ingreso(@RequestParam(required = false) String q,
                          @RequestParam(required = false) Long donante,
                          Model model) {
        // 1. Donante elegido: se muestra el formulario de bienes
        if (donante != null) {
            DonanteDTO elegido = donanteClientService.obtener(donante);
            if (elegido == null) {
                model.addAttribute("mensajeError", "El donante no existe.");
            } else {
                model.addAttribute("donante", elegido);
                model.addAttribute("categorias", entidadClientService.obtenerCategoriasConSubcategorias());
                if (!model.containsAttribute("ingresoForm")) {
                    model.addAttribute("ingresoForm", new IngresoForm());
                }
                return "admin/ingreso";
            }
        }

        // 2. Búsqueda
        model.addAttribute("q", q);
        if (q != null && !q.isBlank()) {
            try {
                model.addAttribute("resultados", donanteClientService.buscar(q.trim()));
            } catch (RestClientException e) {
                System.err.println("Error al buscar donantes: " + e.getMessage());
                model.addAttribute("mensajeError", "No se pudo buscar el donante. El servicio de donaciones no respondió.");
            }
        }
        return "admin/ingreso";
    }

    @PostMapping
    public String registrar(IngresoForm form, RedirectAttributes redirectAttributes) {
        String error = form.validar();
        if (error != null) {
            return volver(form, error, redirectAttributes);
        }
        try {
            DonacionesCreadasDTO creadas = donacionClientService.registrarDonacion(form.toRequest());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Ingreso registrado: " + creadas.cantidad() + " donación(es) en depósito. Ya están disponibles para asignar.");
            return "redirect:/admin/ingreso";
        } catch (RestClientException e) {
            return volver(form, MensajesDeError.delServicio(e, "No se pudo registrar el ingreso."), redirectAttributes);
        }
    }

    private String volver(IngresoForm form, String error, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("ingresoForm", form);
        redirectAttributes.addFlashAttribute("mensajeError", error);
        if (form.getDonanteId() != null) {
            redirectAttributes.addAttribute("donante", form.getDonanteId());
        }
        return "redirect:/admin/ingreso";
    }
}