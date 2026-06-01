package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.ConfirmacionDTO;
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
@RequestMapping("/donaciones-service/asignaciones")
public class AsignacionController {
    private final AsignacionService asignacionService;
    private final DonacionRepository donacionRepo;

    public AsignacionController(AsignacionService asignacionService, DonacionRepository donacionRepo) {
        this.asignacionService = asignacionService;
        this.donacionRepo = donacionRepo;
    }

    @PostMapping("/ejecutar/{donacionId}")
    public ResponseEntity<?> ejecutar(
            @PathVariable Long donacionId){
        DonacionIndependiente donacion = donacionRepo.findById(donacionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La donación no existe"));

        ResultadoAsignacion resultadoOriginal = asignacionService.ejecutar(donacion);
        return ResponseEntity.ok(mapearRespuesta(resultadoOriginal));
    }
    @GetMapping("/ranking/{donacionId}")
    public  ResponseEntity<?> ranking(@PathVariable Long donacionId) {
        ResultadoAsignacion resultado = asignacionService.obtenerRankingGuardado(donacionId);

        if(resultado==null) {
            return  ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapearRespuesta(resultado));
    }
    @PostMapping("/confirmar")
    public ResponseEntity<String> confirmar(@RequestBody ConfirmacionDTO confirmacion){
        asignacionService.confirmarAsignacion(confirmacion.donacionId(), confirmacion.necesidadId());
        return ResponseEntity.ok("Asignacion confirmada exitosamente.");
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
