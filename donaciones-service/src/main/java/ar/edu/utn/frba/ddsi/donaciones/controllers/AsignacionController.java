package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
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
@RequestMapping("/donaciones-service/donaciones/{donacionId}/asignaciones")
public class AsignacionController {
    private final AsignacionService asignacionService;
    private final DonacionRepository donacionRepo;

    public AsignacionController(AsignacionService asignacionService, DonacionRepository donacionRepo) {
        this.asignacionService = asignacionService;
        this.donacionRepo = donacionRepo;
    }

    @PostMapping
    public ResponseEntity<?> generarAsignaciones(@PathVariable Long donacionId) {
        DonacionIndependiente donacion = donacionRepo.findById(donacionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La donación no existe"));

        ResultadoAsignacion resultadoOriginal = asignacionService.ejecutar(donacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapearRespuesta(resultadoOriginal));
    }

    @GetMapping
    public ResponseEntity<?> obtenerAsignaciones(@PathVariable Long donacionId) {
        ResultadoAsignacion resultado = asignacionService.obtenerRankingGuardado(donacionId);

        if(resultado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapearRespuesta(resultado));
    }

    @PutMapping("/{necesidadId}")
    public ResponseEntity<String> confirmarAsignacion(
            @PathVariable Long donacionId,
            @PathVariable Long necesidadId) {
        asignacionService.confirmarAsignacion(donacionId, necesidadId);
        return ResponseEntity.ok("Asignación confirmada exitosamente.");
    }


    private Map<String, Object> mapearRespuesta(ResultadoAsignacion resultadoAsignacion) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("huboInterseccion",resultadoAsignacion.isHuboInterseccion());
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
        if(!resultadoAsignacion.isHuboInterseccion()){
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
        }
        return respuesta;
    }
}
