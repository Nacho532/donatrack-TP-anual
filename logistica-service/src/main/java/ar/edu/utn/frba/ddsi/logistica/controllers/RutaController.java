package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.AsignarChoferRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.planificador.RutaResumenDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoChofer;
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
    private final AccesoChofer accesoChofer;

    public RutaController(RutaService rutaService, AccesoEntidad accesoEntidad, AccesoDonante accesoDonante,
                          AccesoChofer accesoChofer) {
        this.rutaService = rutaService;
        this.accesoEntidad = accesoEntidad;
        this.accesoDonante = accesoDonante;
        this.accesoChofer = accesoChofer;
    }

    /** Detalle de una ruta: la persona administradora, o el chofer si es suya. */
    @GetMapping("/{id}")
    public ResponseEntity<Ruta> obtenerPorId(@PathVariable String id, HttpServletRequest request) {
        try {
            Ruta ruta = rutaService.obtenerPorId(new ObjectId(id));
            accesoChofer.verificar(request, ruta);
            return ResponseEntity.ok(ruta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Inicio del recorrido (E3: "el chofer indica el inicio de su ruta"). El chofer solo puede iniciar las suyas y
     * queda registrado con su nombre; la persona administradora puede iniciarla en su lugar.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable String id, @RequestBody ActualizarEstadoRutaRequest request,
                                              HttpServletRequest http) {
        if (!"INICIADA".equalsIgnoreCase(request.estado())) {
            return ResponseEntity.badRequest().body("Transicion de estado no soportada: " + request.estado());
        }
        try {
            ObjectId rutaId = new ObjectId(id);
            Ruta ruta = rutaService.obtenerPorId(rutaId);
            accesoChofer.verificar(http, ruta);
            String chofer = ruta.getChoferNombre() != null ? ruta.getChoferNombre()
                    : request.chofer() != null && !request.chofer().isBlank() ? request.chofer() : "Administración";
            return ResponseEntity.ok(rutaService.iniciarRecorrido(rutaId, chofer));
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
    public ResponseEntity<?> finalizarRuta(@PathVariable String id, HttpServletRequest request) {
        try {
            ObjectId rutaId = new ObjectId(id);
            accesoChofer.verificar(request, rutaService.obtenerPorId(rutaId));
            return ResponseEntity.ok(rutaService.finalizarRuta(rutaId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /** Asigna (o quita, con choferId null) el chofer de una ruta planificada. Solo ADMIN (F11). */
    @PutMapping("/{id}/chofer")
    public ResponseEntity<?> asignarChofer(@PathVariable String id, @RequestBody AsignarChoferRequest request) {
        try {
            return ResponseEntity.ok(new RutaResumenDTO(
                    rutaService.asignarChofer(new ObjectId(id), request.choferId(), request.choferNombre())));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    /** Listado para la persona administradora, con filtros opcionales por estado y por chofer (F11). */
    @GetMapping
    public ResponseEntity<List<RutaResumenDTO>> obtenerRutas(
            @RequestParam(required = false, name = "estado") String estadoStr,
            @RequestParam(required = false, name = "choferId") String choferId) {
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
                .filter(r -> choferId == null || r.esDelChofer(choferId))
                .map(RutaResumenDTO::new)
                .toList();
        return ResponseEntity.ok(rutasDTO);
    }

    /** Las rutas del chofer del token que todavía no terminaron (y las que terminó hoy). Solo CHOFER (P36). */
    @GetMapping("/mias")
    public ResponseEntity<List<RutaResumenDTO>> mias(HttpServletRequest request) {
        return ResponseEntity.ok(rutaService.obtenerDelChofer(accesoChofer.usuario(request)).stream()
                .map(RutaResumenDTO::new).toList());
    }

    /** Su ruta en curso con la última ubicación del camión, para el mapa del chofer (P36). */
    @GetMapping("/mias/activas")
    public ResponseEntity<List<CamionEnRutaDTO>> miasActivas(HttpServletRequest request) {
        return ResponseEntity.ok(rutaService.obtenerActivasDelChofer(accesoChofer.usuario(request)));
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
