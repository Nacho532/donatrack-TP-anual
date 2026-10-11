package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import org.bson.types.ObjectId;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
    public ResponseEntity<Entrega> obtenerPorId(@PathVariable String id) {
        try {
            return ResponseEntity.ok(entregaService.obtenerPorId(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable String id, @RequestBody ActualizarEstadoEntregaRequest request) {
        String estado = request.estado() == null ? "" : request.estado().toUpperCase();
        String usuarioResponsable = usuarioODefault(request.usuarioResponsable());

        try {
            ObjectId objectId = new ObjectId(id);
            if (ESTADO_ENTREGADA.equals(estado)) {
                List<Foto> fotos = request.fotos() == null
                        ? List.of()
                        : request.fotos().stream().map(f -> new Foto(f.rutaArchivo(), f.nombre())).toList();
                return ResponseEntity.ok(entregaService.confirmarRecepcion(objectId, fotos, usuarioResponsable));
            }
            if (ESTADO_NO_RECIBIDA.equals(estado)) {
                return ResponseEntity.ok(entregaService.registrarNoRecibida(objectId, request.motivo(), usuarioResponsable));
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
    @GetMapping("/entidades/{id}")
    public ResponseEntity<List<EntregaDTO>> obtenerEntregasDeEntidad(
            @PathVariable Long id,
            @RequestParam(required = false) String estado) {
        try {
            List<Entrega> entregas = entregaService.obtenerPorEntidad(id, aEstado(estado));
            return ResponseEntity.ok(entregas.stream().map(EntregaDTO::new).toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<EntregaDTO>> obtenerTodasFiltradas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Boolean conFotos,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) Integer limite) {
        try {
            List<Entrega> entregas = entregaService.obtenerFiltradas(
                    aEstado(estado), conFotos, desde != null ? desde.atStartOfDay() : null, limite);
            return ResponseEntity.ok(entregas.stream().map(EntregaDTO::new).toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private EstadoEntrega aEstado(String estado) {
        return estado == null ? null : EstadoEntrega.valueOf(estado.toUpperCase());
    }
}
