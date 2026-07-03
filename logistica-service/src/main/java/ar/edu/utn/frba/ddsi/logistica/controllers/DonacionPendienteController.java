package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.LogisticaDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
import ar.edu.utn.frba.ddsi.logistica.services.DonacionPendienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logistica-service/donaciones-pendientes")
public class DonacionPendienteController {

    private final DonacionPendienteService donacionPendienteService;

    public DonacionPendienteController(DonacionPendienteService donacionPendienteService) {
        this.donacionPendienteService = donacionPendienteService;
    }

    @PostMapping
    public ResponseEntity<Void> recibirDonacionAsignada(@RequestBody LogisticaDonacionRequest request) {
        donacionPendienteService.recibirDonacionAsignada(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<List<DonacionAEntregar>> obtenerPendientes() {
        return ResponseEntity.ok(donacionPendienteService.obtenerPendientes());
    }
}
