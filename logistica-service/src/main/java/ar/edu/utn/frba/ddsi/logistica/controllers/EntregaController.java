package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ActualizarEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Foto;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoChofer;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoDonante;
import ar.edu.utn.frba.ddsi.logistica.security.AccesoEntidad;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import jakarta.servlet.http.HttpServletRequest;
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
    private static final int MAX_MOTIVO = 500;

    private final EntregaService entregaService;
    private final AccesoEntidad accesoEntidad;
    private final AccesoDonante accesoDonante;
    private final AccesoChofer accesoChofer;

    public EntregaController(EntregaService entregaService, AccesoEntidad accesoEntidad, AccesoDonante accesoDonante,
                             AccesoChofer accesoChofer) {
        this.entregaService = entregaService;
        this.accesoEntidad = accesoEntidad;
        this.accesoDonante = accesoDonante;
        this.accesoChofer = accesoChofer;
    }

    /**
     * Las entregas de una donación, de la primera a la última (trazabilidad del donante, P12). Un donante solo ve
     * las de sus donaciones (403).
     */
    @GetMapping("/donaciones/{donacionId}")
    public ResponseEntity<List<EntregaDTO>> obtenerPorDonacion(@PathVariable Long donacionId, HttpServletRequest httpRequest) {
        List<Entrega> entregas = entregaService.obtenerPorDonacion(donacionId);
        entregas.forEach(e -> accesoDonante.verificar(httpRequest, e.getDonanteId()));
        return ResponseEntity.ok(entregas.stream()
                .sorted(java.util.Comparator.comparing(Entrega::getIdAsString))
                .map(EntregaDTO::new).toList());
    }

    /** Una entrega. Una entidad solo ve las suyas. */
    @GetMapping("/{id}")
    public ResponseEntity<EntregaDTO> obtenerPorId(@PathVariable String id, HttpServletRequest httpRequest) {
        try {
            Entrega entrega = entregaService.obtenerPorId(new ObjectId(id));
            accesoEntidad.verificar(httpRequest, entrega.getEntidadBeneficiariaId());
            return ResponseEntity.ok(new EntregaDTO(entrega));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * La entidad confirma la recepción (con fotos) o informa que no la recibió (con motivo). El chofer solo puede
     * informar que no se pudo entregar (con motivo), y solo en una ruta suya en curso. Solo desde EN_TRASLADO (409 si
     * no) y solo sobre entregas propias (403).
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> actualizarEstado(@PathVariable String id, @RequestBody ActualizarEstadoEntregaRequest request,
                                              HttpServletRequest httpRequest) {
        String estado = request.estado() == null ? "" : request.estado().toUpperCase();
        String usuarioResponsable = usuarioODefault(request.usuarioResponsable());

        try {
            ObjectId objectId = new ObjectId(id);
            if (accesoChofer.esChofer(httpRequest)) {
                if (!ESTADO_NO_RECIBIDA.equals(estado)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("El chofer solo puede informar que la entrega no se pudo realizar.");
                }
                accesoChofer.verificarEntrega(httpRequest, objectId);
            } else {
                accesoEntidad.verificar(httpRequest, entregaService.obtenerPorId(objectId).getEntidadBeneficiariaId());
            }
            if (ESTADO_ENTREGADA.equals(estado)) {
                List<Foto> fotos = request.fotos() == null
                        ? List.of()
                        : request.fotos().stream().map(f -> new Foto(f.rutaArchivo(), f.nombre())).toList();
                return ResponseEntity.ok(new EntregaDTO(entregaService.confirmarRecepcion(objectId, fotos, usuarioResponsable)));
            }
            if (ESTADO_NO_RECIBIDA.equals(estado)) {
                String motivo = request.motivo() == null ? "" : request.motivo().strip();
                if (motivo.isEmpty() || motivo.length() > MAX_MOTIVO) {
                    return ResponseEntity.badRequest().body("Indicá el motivo (hasta " + MAX_MOTIVO + " caracteres).");
                }
                return ResponseEntity.ok(new EntregaDTO(entregaService.registrarNoRecibida(objectId, motivo, usuarioResponsable)));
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

    /** Las entregas de una entidad. Una entidad solo pide las suyas. */
    @GetMapping("/entidades/{id}")
    public ResponseEntity<List<EntregaDTO>> obtenerEntregasDeEntidad(
            @PathVariable Long id,
            @RequestParam(required = false) String estado,
            HttpServletRequest httpRequest) {
        accesoEntidad.verificar(httpRequest, id);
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
