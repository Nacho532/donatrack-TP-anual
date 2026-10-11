package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.InventarioItemDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonacionClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/asignacion")
public class AdminAsignacionController {

    private static final List<String> NOMBRES_ALGORITMOS = List.of(
            "Compatibilidad semántica",
            "Prioridad a entidades subatendidas");

    private final DonacionClientService donacionClientService;

    public AdminAsignacionController(DonacionClientService donacionClientService) {
        this.donacionClientService = donacionClientService;
    }

    @GetMapping
    public String asignacion(@RequestParam(required = false) Long donacion, Model model) {
        List<InventarioItemDTO> pendientes;
        try {
            pendientes = donacionClientService.obtenerPorEstados(List.of("EN_DEPOSITO")).stream()
                    .map(InventarioItemDTO::desde)
                    .sorted(Comparator.comparing(InventarioItemDTO::id))
                    .toList();
        } catch (RestClientException e) {
            System.err.println("Error al obtener donaciones pendientes: " + e.getMessage());
            model.addAttribute("pendientes", List.of());
            model.addAttribute("mensajeError", "No se pudieron cargar las donaciones. El servicio de donaciones no respondió.");
            return "admin/asignacion";
        }

        model.addAttribute("pendientes", pendientes);
        if (pendientes.isEmpty()) {
            return "admin/asignacion";
        }

        // Si no viene una donación válida, se muestra la primera pendiente
        InventarioItemDTO elegida = pendientes.stream()
                .filter(p -> p.id().equals(donacion))
                .findFirst()
                .orElse(pendientes.getFirst());
        model.addAttribute("donacion", elegida);

        try {
            model.addAttribute("resultado", donacionClientService.obtenerSugerencias(elegida.id()));
        } catch (RestClientException e) {
            System.err.println("Error al obtener sugerencias: " + e.getMessage());
            model.addAttribute("mensajeError", "No se pudieron cargar las sugerencias de esta donación.");
        }
        model.addAttribute("nombresAlgoritmos", NOMBRES_ALGORITMOS);
        return "admin/asignacion";
    }

    @PostMapping("/{donacionId}/sugerencias")
    public String calcularSugerencias(@PathVariable Long donacionId, RedirectAttributes redirectAttributes) {
        try {
            donacionClientService.calcularSugerencias(donacionId);
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    MensajesDeError.delServicio(e, "No se pudieron calcular las sugerencias."));
        }
        redirectAttributes.addAttribute("donacion", donacionId);
        return "redirect:/admin/asignacion";
    }

    @PostMapping("/{donacionId}/confirmar")
    public String confirmar(@PathVariable Long donacionId,
                            @RequestParam Long necesidadId,
                            @RequestParam(required = false) Double volumenM3,
                            @RequestParam(required = false) String entidad,
                            RedirectAttributes redirectAttributes) {
        if (volumenM3 == null || volumenM3 <= 0) {
            redirectAttributes.addFlashAttribute("mensajeError", "Indicá el volumen de la donación en m³ (mayor a cero).");
            redirectAttributes.addAttribute("donacion", donacionId);
            return "redirect:/admin/asignacion";
        }
        try {
            donacionClientService.confirmarAsignacion(donacionId, necesidadId, volumenM3);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Donación #" + donacionId + " asignada" + (entidad != null ? " a " + entidad : "")
                            + ". Se notificó a la persona donante y a la entidad, y quedó pendiente de entrega en logística.");
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    MensajesDeError.delServicio(e, "No se pudo confirmar la asignación."));
            redirectAttributes.addAttribute("donacion", donacionId);
        }
        return "redirect:/admin/asignacion";
    }

    @PostMapping("/masiva")
    public String asignacionMasiva(RedirectAttributes redirectAttributes) {
        try {
            redirectAttributes.addFlashAttribute("mensajeExito", donacionClientService.ejecutarAsignacionMasiva());
        } catch (RestClientException e) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    MensajesDeError.delServicio(e, "No se pudo ejecutar la asignación masiva."));
        }
        return "redirect:/admin/asignacion";
    }
}