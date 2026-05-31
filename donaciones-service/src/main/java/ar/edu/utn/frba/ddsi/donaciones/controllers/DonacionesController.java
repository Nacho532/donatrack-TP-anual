package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donaciones")
public class DonacionesController {

    private final DonacionService donacionService;

    public DonacionesController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionesResponse registrarDonacion(@RequestBody DatosRecibidosDonaciones request) {
        return this.donacionService.registrarDonacion(request);
    }

    @GetMapping
    public ResponseEntity<List<DonacionResumidaDTO>> obtenerTodas() {
        return ResponseEntity.ok(this.donacionService.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonacionResumidaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(this.donacionService.obtenerPorId(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DonacionResumidaDTO> actualizarParcial(@PathVariable Long id, @RequestBody PatchDonacionDTO patchData) {
        DonacionResumidaDTO actualizada = this.donacionService.actualizarParcial(id, patchData);
        return ResponseEntity.ok(actualizada);
    }

}