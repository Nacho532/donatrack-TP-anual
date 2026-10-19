package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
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
    public ResponseEntity<List<DonacionResumidaDTO>> obtenerTodas(
            @RequestParam(name = "estado", required = false) List<EstadoDonacion> estados,
            @RequestParam(required = false) Long donanteId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(name = "subcategoriaId", required = false) List<Long> subcategoriaIds) {
        return ResponseEntity.ok(this.donacionService.buscar(donanteId, estados, categoriaId, subcategoriaIds));
    }

    @PostMapping("/{id}/baja")
    public ResponseEntity<DonacionResumidaDTO> darDeBaja(@PathVariable Long id, @RequestBody BajaDonacionRequest request) {
        return ResponseEntity.ok(this.donacionService.darDeBaja(id, request.motivo(), request.usuarioResponsable()));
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