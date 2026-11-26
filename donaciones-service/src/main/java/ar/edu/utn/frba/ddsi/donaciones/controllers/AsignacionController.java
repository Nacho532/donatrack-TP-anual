package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.ConfirmarAsignacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.services.asignacion.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/donaciones-service")
public class AsignacionController {
    private final AsignacionService asignacionService;
    private final DonacionRepository donacionRepo;

    public AsignacionController(AsignacionService asignacionService, DonacionRepository donacionRepo) {
        this.asignacionService = asignacionService;
        this.donacionRepo = donacionRepo;
    }

    @PostMapping("/donaciones/{donacionId}/asignaciones")
    public ResponseEntity<?> generarAsignacionesindividuales(@PathVariable Long donacionId) {
        DonacionIndependiente donacion = donacionRepo.findById(donacionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La donación no existe"));

        ResultadoAsignacion resultadoOriginal = asignacionService.ejecutar(donacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapearRespuesta(resultadoOriginal));
    }

    @GetMapping("/donaciones/{donacionId}/asignaciones")
    public ResponseEntity<?> obtenerAsignaciones(@PathVariable Long donacionId) {
        ResultadoAsignacion resultado = asignacionService.obtenerRankingGuardado(donacionId);

        if(resultado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapearRespuesta(resultado));
    }

    @PutMapping("/donaciones/{donacionId}/asignaciones/{necesidadId}")
    public ResponseEntity<String> confirmarAsignacion(
            @PathVariable Long donacionId,
            @PathVariable Long necesidadId,
            @RequestBody ConfirmarAsignacionRequest request) {
        asignacionService.confirmarAsignacion(donacionId, necesidadId, request.volumenM3(), request.usuarioResponsable());
        return ResponseEntity.ok("Asignación confirmada exitosamente.");
    }

    @PostMapping("/asignaciones-masivas")
    public ResponseEntity<String> generarAsignaciones() {

        int donacionesProcesadas = asignacionService.procesarLoteDonacionesMasivo();

        return ResponseEntity.ok("Ejecucion a demanda finalizada. Se procesaron: " + donacionesProcesadas + " donaciones." );
    }

    private Map<String, Object> mapearRespuesta(ResultadoAsignacion resultadoAsignacion) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("huboInterseccion",resultadoAsignacion.isHuboInterseccion());
        // Nombre de cada algoritmo, en el mismo orden que resultadosPorAlgoritmo
        respuesta.put("algoritmos", asignacionService.nombresDeAlgoritmos());
        List<ResultadoResponse> interseccion = resultadoAsignacion.getInterseccion().stream()
                .map(n -> new ResultadoResponse(
                        n.getId(),
                        n.getEntidad().getId(),
                        n.getEntidad().getRazonSocial(),
                        n.getDescripcion(),
                        n.getCantidadRequerida().getValor(),
                        n.getTipo().name()
                ))
                .toList();
        respuesta.put("interseccion", interseccion);
        // El ranking de cada algoritmo va siempre: con coincidencias, el SSR lo usa para numerarlas según los dos
        List<List<ResultadoResponse>> algoritmos = resultadoAsignacion.getResultadosPorAlgoritmo().stream()
                .map(listaAlgoritmo -> listaAlgoritmo.stream()
                                .map( n -> new ResultadoResponse(
                                n.getId(),
                                n.getEntidad().getId(),
                                n.getEntidad().getRazonSocial(),
                                n.getDescripcion(),
                                n.getCantidadRequerida().getValor(),
                                n.getTipo().name()
                        )).toList()
                        ).toList();
        respuesta.put("resultadosPorAlgoritmo", algoritmos);
        return respuesta;
    }
}
