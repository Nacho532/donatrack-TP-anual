package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ConfirmarRecepcionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.RegistrarNoRecibidaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.infrastructure.LogisticaEventPublisher;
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

    private final EntregaService entregaService;
    private final LogisticaEventPublisher logisticaEventPublisher;

    public EntregaController(EntregaService entregaService, LogisticaEventPublisher logisticaEventPublisher) {
        this.entregaService = entregaService;
        this.logisticaEventPublisher = logisticaEventPublisher;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Entrega> obtenerPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(entregaService.obtenerPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/confirmar-recepcion")
    public ResponseEntity<?> confirmarRecepcion(@PathVariable Long id, @RequestBody ConfirmarRecepcionRequest request) {
        try {
            List<Foto> fotos = request.fotos().stream()
                    .map(f -> new Foto(f.rutaArchivo(), f.nombre()))
                    .toList();
            String usuarioResponsable = usuarioODefault(request.usuarioResponsable());
            return ResponseEntity.ok(entregaService.confirmarRecepcion(id, fotos, usuarioResponsable));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/no-recibida")
    public ResponseEntity<?> registrarNoRecibida(@PathVariable Long id, @RequestBody RegistrarNoRecibidaRequest request) {
        try {
            String usuarioResponsable = usuarioODefault(request.usuarioResponsable());
            return ResponseEntity.ok(entregaService.registrarNoRecibida(id, request.motivo(), usuarioResponsable));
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
