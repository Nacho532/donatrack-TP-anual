package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logistica-service/rutas")
public class RutaController {

    private final RutaService rutaService;

    public RutaController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    @GetMapping
    public ResponseEntity<List<Ruta>> obtenerTodas(@RequestParam(required = false) String estado) {
        if (estado != null) {
            try {
                EstadoRuta estadoRuta = EstadoRuta.valueOf(estado.toUpperCase());
                return ResponseEntity.ok(rutaService.obtenerPorEstado(estadoRuta));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        return ResponseEntity.ok(rutaService.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ruta> obtenerPorId(@PathVariable String id) {
        try {
            return ResponseEntity.ok(rutaService.obtenerPorId(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable String id, @RequestBody ActualizarEstadoRutaRequest request) {
        if (!"INICIADA".equalsIgnoreCase(request.estado())) {
            return ResponseEntity.badRequest().body("Transicion de estado no soportada: " + request.estado());
        }
        try {
            return ResponseEntity.ok(rutaService.iniciarRecorrido(new ObjectId(id), request.chofer()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/seguimiento")
    public ResponseEntity<?> obtenerSeguimiento(@PathVariable String id) {
        try {
            return ResponseEntity.ok(rutaService.obtenerSeguimiento(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizarRuta(@PathVariable String id) {
        try {
            return ResponseEntity.ok(rutaService.finalizarRuta(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
