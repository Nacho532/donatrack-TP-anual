package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarUbicacionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.CambiarEstadoCamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.exception.CamionNoEncontradoException;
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
    public ResponseEntity<?> obtenerPorId(@PathVariable String id) {
        try {
            return ResponseEntity.ok(camionService.obtenerPorId(idDe(id)));
        } catch (IllegalArgumentException e) {
            return noEncontrado(e);
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CamionRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(camionService.crear(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable String id, @RequestBody CamionRequest request) {
        try {
            return ResponseEntity.ok(camionService.actualizar(idDe(id), request));
        } catch (CamionNoEncontradoException e) {
            return noEncontrado(e);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        try {
            camionService.eliminar(idDe(id));
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return noEncontrado(e);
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
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable String id, @RequestBody CambiarEstadoCamionRequest request) {
        EstadoCamion estado;
        try {
            estado = EstadoCamion.valueOf(request.estado().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body("Estado inválido: " + request.estado());
        }
        try {
            return ResponseEntity.ok(camionService.cambiarEstado(idDe(id), estado));
        } catch (IllegalArgumentException e) {
            return noEncontrado(e);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /** Un id que no tiene el formato de Mongo no puede ser de ningún camión: se trata como inexistente (404). */
    private static ObjectId idDe(String id) {
        if (id == null || !ObjectId.isValid(id)) {
            throw new CamionNoEncontradoException("El camión no existe.");
        }
        return new ObjectId(id);
    }

    private static ResponseEntity<String> noEncontrado(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
}
