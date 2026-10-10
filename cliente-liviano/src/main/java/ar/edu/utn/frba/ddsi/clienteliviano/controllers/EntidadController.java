package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.EntregaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.FotoDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.NecesidadForm;
import ar.edu.utn.frba.ddsi.clienteliviano.services.AlmacenFotosService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.EntidadClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/entidad")
public class EntidadController {

    private final EntidadClientService entidadClientService;
    private final LogisticaClientService logisticaClientService;
    private final AlmacenFotosService almacenFotosService;
    // TODO: reemplazar por la entidad del usuario logueado cuando haya autenticación
    private final Long entidadActualId;

    public EntidadController(EntidadClientService entidadClientService,
                             LogisticaClientService logisticaClientService,
                             AlmacenFotosService almacenFotosService,
                             @Value("${cliente.entidad-actual-id}") Long entidadActualId) {
        this.entidadClientService = entidadClientService;
        this.logisticaClientService = logisticaClientService;
        this.almacenFotosService = almacenFotosService;
        this.entidadActualId = entidadActualId;
    }

    // Disponible en todas las vistas del portal (chip del topbar)
    @ModelAttribute("entidadActual")
    public EntidadBeneficiariaDTO entidadActual() {
        return entidadClientService.obtenerEntidad(entidadActualId);
    }

    @GetMapping("/necesidades")
    public String necesidades(Model model) {
        model.addAttribute("categorias", entidadClientService.obtenerCategoriasConSubcategorias());
        return "entidad/necesidades";
    }

    @PostMapping("/necesidades")
    public String publicarNecesidad(NecesidadForm form, RedirectAttributes redirectAttributes) {
        if (!form.esValido()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Completá todos los campos obligatorios con valores válidos.");
            return "redirect:/entidad/necesidades";
        }
        try {
            entidadClientService.crearNecesidad(entidadActualId, form.toRequest());
            redirectAttributes.addFlashAttribute("mensajeExito", "La necesidad fue publicada correctamente.");
        } catch (RestClientException e) {
            System.err.println("Error al publicar necesidad: " + e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo publicar la necesidad. Intentá nuevamente más tarde.");
        }
        return "redirect:/entidad/necesidades";
    }

    @GetMapping("/mis-asignaciones")
    public String misAsignaciones(Model model) {
        List<EntregaDTO> entregas = logisticaClientService.obtenerEntregasDeEntidad(entidadActualId);

        model.addAttribute("entregas", entregas);
        model.addAttribute("pendientes", logisticaClientService.obtenerPendientesDeEntidad(entidadActualId, entregas));
        return "entidad/mis-asignaciones";
    }

    @GetMapping("/confirmar-entrega")
    public String confirmarEntrega(@RequestParam(required = false) String entregaId, Model model) {
        List<EntregaDTO> enTraslado = logisticaClientService.obtenerEntregasEnTraslado(entidadActualId);

        // Sólo se puede confirmar una entrega propia que esté en traslado;
        // si el id pedido no es una de ellas, se muestra la primera disponible
        EntregaDTO seleccionada = enTraslado.stream()
                .filter(e -> e.id().equals(entregaId))
                .findFirst()
                .orElse(enTraslado.isEmpty() ? null : enTraslado.getFirst());

        model.addAttribute("entregasEnTraslado", enTraslado);
        model.addAttribute("entrega", seleccionada);
        return "entidad/confirmar-entrega";
    }

    @PostMapping("/confirmar-entrega/{entregaId}")
    public String confirmarRecepcion(@PathVariable String entregaId,
                                     @RequestParam(name = "evidencia", required = false) List<MultipartFile> evidencia,
                                     RedirectAttributes redirectAttributes) {
        if (!esEntregaPropiaEnTraslado(entregaId)) {
            return entregaNoDisponible(redirectAttributes);
        }

        List<MultipartFile> archivos = evidencia == null ? List.of()
                : evidencia.stream().filter(f -> !f.isEmpty()).toList();

        if (archivos.isEmpty() || !archivos.stream().allMatch(almacenFotosService::esImagenValida)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Adjuntá al menos una foto en formato JPG o PNG.");
            return volverAConfirmar(entregaId, redirectAttributes);
        }

        try {
            List<FotoDTO> fotos = new ArrayList<>();
            for (MultipartFile archivo : archivos) {
                fotos.add(almacenFotosService.guardar(archivo));
            }
            logisticaClientService.confirmarRecepcion(entregaId, fotos, usuarioResponsable());
            redirectAttributes.addFlashAttribute("mensajeExito", "Recepción confirmada. Se notificará a la persona donante.");
            return "redirect:/entidad/mis-asignaciones";
        } catch (IOException | RestClientException e) {
            System.err.println("Error al confirmar la entrega " + entregaId + ": " + e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo confirmar la recepción. Intentá nuevamente más tarde.");
            return volverAConfirmar(entregaId, redirectAttributes);
        }
    }

    @PostMapping("/confirmar-entrega/{entregaId}/no-recibida")
    public String registrarNoRecibida(@PathVariable String entregaId,
                                      @RequestParam(required = false) String motivo,
                                      RedirectAttributes redirectAttributes) {
        if (!esEntregaPropiaEnTraslado(entregaId)) {
            return entregaNoDisponible(redirectAttributes);
        }

        if (motivo == null || motivo.isBlank()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Indicá el motivo por el que no se recibió la donación.");
            return volverAConfirmar(entregaId, redirectAttributes);
        }

        try {
            logisticaClientService.registrarNoRecibida(entregaId, motivo.trim(), usuarioResponsable());
            redirectAttributes.addFlashAttribute("mensajeExito", "Se registró la entrega como no recibida y se avisó al equipo de logística.");
            return "redirect:/entidad/mis-asignaciones";
        } catch (RestClientException e) {
            System.err.println("Error al registrar no recibida la entrega " + entregaId + ": " + e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo registrar la entrega como no recibida. Intentá nuevamente más tarde.");
            return volverAConfirmar(entregaId, redirectAttributes);
        }
    }

    @GetMapping("/tracking")
    public String tracking(Model model) {
        model.addAttribute("camiones", logisticaClientService.obtenerCamionesEnRutaHacia(entidadActualId));
        return "entidad/entidad-tracking";
    }

    private boolean esEntregaPropiaEnTraslado(String entregaId) {
        return logisticaClientService.obtenerEntregasEnTraslado(entidadActualId).stream()
                .anyMatch(e -> e.id().equals(entregaId));
    }

    private String entregaNoDisponible(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("mensajeError", "Esa entrega no está en traslado hacia tu entidad.");
        return "redirect:/entidad/confirmar-entrega";
    }

    private String volverAConfirmar(String entregaId, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("entregaId", entregaId);
        return "redirect:/entidad/confirmar-entrega";
    }

    private String usuarioResponsable() {
        EntidadBeneficiariaDTO entidad = entidadActual();
        return entidad != null ? entidad.razonSocial() : null;
    }
}
