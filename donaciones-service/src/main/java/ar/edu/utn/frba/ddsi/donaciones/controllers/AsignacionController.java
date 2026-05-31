package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.services.asignacion.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/asignaciones")
public class AsignacionController {
    private final AsignacionService asignacionService;
    private final DonacionRepository donacionRepo;

    public AsignacionController(AsignacionService asignacionService, DonacionRepository donacionRepo) {
        this.asignacionService = asignacionService;
        this.donacionRepo = donacionRepo;
    }

    @PostMapping("/ejecutar/{donacionId}")
    public ResponseEntity<ResultadoAsignacion> ejecutar(
            @PathVariable Long donacionId){
        DonacionIndependiente donacion = donacionRepo.findById(donacionId)
                .orElseThrow(() -> new RuntimeException("Donacion no encontrada"));
        return ResponseEntity.ok(asignacionService.ejecutar(donacion));
    }
    @GetMapping("/ranking/{donacionId}")
    public  ResponseEntity<ResultadoAsignacion> ranking(@PathVariable Long donacionId) {
        ResultadoAsignacion resultado = asignacionService.obtenerRankingGuardado(donacionId);

        if(resultado==null) {
            return  ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(resultado);
    }
}
