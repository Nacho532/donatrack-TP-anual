package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.DonacionAEntregarDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoEntidad;
import ar.edu.utn.frba.ddsi.logistica.services.DonacionPendienteService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/logistica-service/donaciones")
public class DonacionPendienteController {

    private final DonacionPendienteService donacionPendienteService;
    private final AccesoEntidad accesoEntidad;

    public DonacionPendienteController(DonacionPendienteService donacionPendienteService, AccesoEntidad accesoEntidad) {
        this.donacionPendienteService = donacionPendienteService;
        this.accesoEntidad = accesoEntidad;
    }

    @PostMapping
    public ResponseEntity<Void> recibirDonacionAsignada(@RequestBody LogisticaDonacionRequest request) {
        donacionPendienteService.recibirDonacionAsignada(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<List<DonacionAEntregar>> obtener(@RequestParam(required = false) Boolean requiereRevisionManual) {
        if (requiereRevisionManual != null) {
            return ResponseEntity.ok(donacionPendienteService.obtenerPorRevisionManual(requiereRevisionManual));
        }
        return ResponseEntity.ok(donacionPendienteService.obtenerPendientes());
    }
    /** Revisión de una donación que el planificador no pudo asignar (persona administradora): vuelve a planificarse. */
    @PostMapping("/{donacionId}/replanificar")
    public ResponseEntity<?> replanificar(@PathVariable Long donacionId, @RequestBody RevisionRequest request) {
        try {
            return ResponseEntity.ok(new DonacionAEntregarDTO(
                    donacionPendienteService.replanificar(donacionId, responsable(request))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    /** Revisión de una entrega no recibida (persona administradora): la donación vuelve al depósito. */
    @PostMapping("/{donacionId}/devolver-al-deposito")
    public ResponseEntity<?> devolverAlDeposito(@PathVariable Long donacionId, @RequestBody RevisionRequest request) {
        if (request == null || request.motivo() == null || request.motivo().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Indicá el motivo."));
        }
        try {
            donacionPendienteService.devolverAlDeposito(donacionId, request.motivo().trim(), responsable(request));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    /** Cuerpo de las acciones de revisión: quién la resuelve y, para devolver al depósito, el motivo. */
    public record RevisionRequest(String motivo, String usuarioResponsable) {}

    private static String responsable(RevisionRequest request) {
        return request == null || request.usuarioResponsable() == null || request.usuarioResponsable().isBlank()
                ? "Administración" : request.usuarioResponsable().trim();
    }

    @GetMapping("/entidades/{id}/pendientes")
    public ResponseEntity<List<DonacionAEntregarDTO>> obtenerPendientesDeEntidad(@PathVariable Long id, HttpServletRequest request) {
        accesoEntidad.verificar(request, id);
        List<DonacionAEntregarDTO> dtos = donacionPendienteService.obtenerPendientesDeEntidad(id).stream()
                .map(DonacionAEntregarDTO::new)
                .toList();
        return ResponseEntity.ok(dtos);
    }
}
