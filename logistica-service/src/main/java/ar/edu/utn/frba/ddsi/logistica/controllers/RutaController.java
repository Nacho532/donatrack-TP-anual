package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.RutaResumenDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoDonante;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoEntidad;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import jakarta.servlet.http.HttpServletRequest;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logistica-service/rutas")
public class RutaController {

    private final RutaService rutaService;
    private final AccesoEntidad accesoEntidad;
    private final AccesoDonante accesoDonante;

    public RutaController(RutaService rutaService, AccesoEntidad accesoEntidad, AccesoDonante accesoDonante) {
        this.rutaService = rutaService;
        this.accesoEntidad = accesoEntidad;
        this.accesoDonante = accesoDonante;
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
    @GetMapping
    public ResponseEntity<List<RutaResumenDTO>> obtenerRutas(
            @RequestParam(required = false, name = "estado") String estadoStr) {

        List<Ruta> rutas;

        if (estadoStr != null) {
            try {
                EstadoRuta estadoEnum = EstadoRuta.valueOf(estadoStr.toUpperCase());
                rutas = rutaService.obtenerPorEstado(estadoEnum);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            rutas = rutaService.obtenerTodas();
        }
        List<RutaResumenDTO> rutasDTO = rutas.stream()
                .map(RutaResumenDTO::new)
                .toList();

        return ResponseEntity.ok(rutasDTO);
    }
    @GetMapping("/donantes/{id}/activas")
    public ResponseEntity<List<CamionEnRutaDTO>> activasDelDonante(@PathVariable Long id, HttpServletRequest request) {
        accesoDonante.verificar(request, id); // un donante, solo las suyas
        return ResponseEntity.ok(rutaService.obtenerActivasDelDonante(id));
    }

    @GetMapping("/entidades/{id}/activas")
    public ResponseEntity<List<CamionEnRutaDTO>> activasDeEntidad(@PathVariable Long id, HttpServletRequest request) {
        accesoEntidad.verificar(request, id); // una entidad, solo sus entregas
        return ResponseEntity.ok(rutaService.obtenerActivasDeEntidad(id));
    }
    @GetMapping("/activas")
    public ResponseEntity<List<CamionEnRutaDTO>> todasActivas() {
        return ResponseEntity.ok(rutaService.obtenerTodasActivas());
    }
}
