package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarUbicacionRequest;
import ar.edu.utn.frba.ddsi.logistica.exception.UbicacionInvalidaException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.EstadoCamion;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logistica-service/camiones")
public class CamionController {

    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    public ResponseEntity<List<Camion>> obtenerTodos(@RequestParam(required = false) EstadoCamion estado) {
        if (estado != null) {
            return ResponseEntity.ok(camionService.obtenerPorEstado(estado));
        }
        return ResponseEntity.ok(camionService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Camion> obtenerPorId(@PathVariable String id) {
        try {
            return ResponseEntity.ok(camionService.obtenerPorId(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Camion camion) {
        try {
            Camion nuevoCamion = camionService.crear(camion);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCamion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable String id, @RequestBody Camion camion) {
        try {
            return ResponseEntity.ok(camionService.actualizar(new ObjectId(id), camion));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        try {
            camionService.eliminar(new ObjectId(id));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/{id}/ubicaciones")
    public ResponseEntity<?> actualizarUbicacion(@PathVariable String id, @RequestBody ActualizarUbicacionRequest request) {
        try {
            Camion camion = camionService.actualizarUbicacion(new ObjectId(id),
                    request.latitud(), request.longitud(), request.velocidad());
            return ResponseEntity.ok(camion);
        } catch (UbicacionInvalidaException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
