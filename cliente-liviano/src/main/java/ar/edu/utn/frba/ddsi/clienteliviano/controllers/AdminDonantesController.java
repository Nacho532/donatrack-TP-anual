package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.RegistroDonanteForm;
import ar.edu.utn.frba.ddsi.clienteliviano.services.RegistroClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/donantes")
public class AdminDonantesController {

    private final RegistroClientService registroClientService;

    public AdminDonantesController(RegistroClientService registroClientService) {
        this.registroClientService = registroClientService;
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) String dato, Model model) {
        if (!model.containsAttribute("donanteForm")) {
            RegistroDonanteForm form = new RegistroDonanteForm();
            // Precarga lo que el admin buscó en Ingreso
            if (dato != null && !dato.isBlank()) {
                if (dato.contains("@")) {
                    form.setEmail(dato.trim());
                } else {
                    form.setDocumento(dato.trim());
                }
            }
            model.addAttribute("donanteForm", form);
        }
        return "admin/donante-form";
    }

    @PostMapping
    public String crear(RegistroDonanteForm form, RedirectAttributes redirectAttributes) {
        String error = form.validarDatos();
        if (error != null) {
            return volver(form, error, redirectAttributes);
        }
        try {
            Long donanteId = registroClientService.crearDonante(form.toRequest());
            redirectAttributes.addFlashAttribute("mensajeExito", "Donante registrado. Ya podés cargar su donación.");
            redirectAttributes.addAttribute("donante", donanteId);
            return "redirect:/admin/ingreso";
        } catch (RestClientException e) {
            return volver(form, MensajesDeError.delServicio(e,
                    "No se pudo registrar el donante. Revisá que el documento no esté ya registrado."), redirectAttributes);
        }
    }

    private String volver(RegistroDonanteForm form, String error, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("donanteForm", form);
        redirectAttributes.addFlashAttribute("mensajeError", error);
        return "redirect:/admin/donantes/nuevo";
    }
}
