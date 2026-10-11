package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.DonacionResumidaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.AdminInventarioService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/inventario")
public class AdminInventarioController {

    // Hasta que haya sesión; después va el nombre del usuario logueado
    private static final String USUARIO_RESPONSABLE = "Administración";

    private final AdminInventarioService adminInventarioService;
    private final DonacionClientService donacionClientService;

    public AdminInventarioController(AdminInventarioService adminInventarioService,
                                     DonacionClientService donacionClientService) {
        this.adminInventarioService = adminInventarioService;
        this.donacionClientService = donacionClientService;
    }

    @GetMapping
    public String inventario(Model model) {
        try {
            model.addAttribute("items", adminInventarioService.obtenerInventario());
        } catch (RestClientException e) {
            System.err.println("Error al obtener el inventario: " + e.getMessage());
            model.addAttribute("items", List.of());
            model.addAttribute("mensajeError", "No se pudo cargar el inventario. El servicio de donaciones no respondió.");
        }
        return "admin/inventario";
    }

    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id, @RequestParam(required = false) String motivo,
                            RedirectAttributes redirectAttributes) {
        try {
            DonacionResumidaDTO resultado = donacionClientService.darDeBaja(
                    id, motivo != null ? motivo.trim() : null, USUARIO_RESPONSABLE);
            boolean vencida = "VENCIDA".equals(String.valueOf(resultado.estado()));
            redirectAttributes.addFlashAttribute("mensajeExito", vencida
                    ? "Lote #" + id + " registrado como vencido. Se notificó a la persona donante."
                    : "Lote #" + id + " cancelado. Se notificó a la persona donante.");
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    MensajesDeError.delServicio(e, "No se pudo dar de baja el lote #" + id + "."));
        }
        return "redirect:/admin/inventario";
    }
}
