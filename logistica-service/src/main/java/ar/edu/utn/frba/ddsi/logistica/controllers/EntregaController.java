package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logistica-service/entregas")
public class EntregaController {

    private static final String ESTADO_ENTREGADA = "ENTREGADA";
    private static final String ESTADO_NO_RECIBIDA = "NO_RECIBIDA";

    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Entrega> obtenerPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(entregaService.obtenerPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestBody ActualizarEstadoEntregaRequest request) {
        String estado = request.estado() == null ? "" : request.estado().toUpperCase();
        String usuarioResponsable = usuarioODefault(request.usuarioResponsable());

        try {
            if (ESTADO_ENTREGADA.equals(estado)) {
                List<Foto> fotos = request.fotos() == null
                        ? List.of()
                        : request.fotos().stream().map(f -> new Foto(f.rutaArchivo(), f.nombre())).toList();
                return ResponseEntity.ok(entregaService.confirmarRecepcion(id, fotos, usuarioResponsable));
            }
            if (ESTADO_NO_RECIBIDA.equals(estado)) {
                return ResponseEntity.ok(entregaService.registrarNoRecibida(id, request.motivo(), usuarioResponsable));
            }
            return ResponseEntity.badRequest().body("Transicion de estado no soportada: " + request.estado());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    private String usuarioODefault(String usuarioResponsable) {
        return (usuarioResponsable == null || usuarioResponsable.isBlank()) ? "Entidad Beneficiaria" : usuarioResponsable;
    }
}
