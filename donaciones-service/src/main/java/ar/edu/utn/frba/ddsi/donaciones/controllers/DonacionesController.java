package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.security.TokenInterceptor;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/donaciones")
public class DonacionesController {

    private final DonacionService donacionService;
    private final DonanteService donanteService;

    public DonacionesController(DonacionService donacionService, DonanteService donanteService) {
        this.donacionService = donacionService;
        this.donanteService = donanteService;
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
            @RequestParam(required = false) Long entidadId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(name = "subcategoriaId", required = false) List<Long> subcategoriaIds,
            @RequestAttribute(name = TokenInterceptor.USUARIO_ID, required = false) String usuarioId,
            @RequestAttribute(name = TokenInterceptor.ROL, required = false) String rol) {
        // Un donante solo ve las suyas: se usa su donanteId (403 si pide el de otro)
        Long donanteVisible = donanteService.donanteVisible(donanteId, usuarioId, rol);
        return ResponseEntity.ok(this.donacionService.buscar(donanteVisible, entidadId, estados, categoriaId, subcategoriaIds));
    }

    @PostMapping("/{id}/baja")
    public ResponseEntity<DonacionResumidaDTO> darDeBaja(@PathVariable Long id, @RequestBody BajaDonacionRequest request) {
        return ResponseEntity.ok(this.donacionService.darDeBaja(id, request.motivo(), request.usuarioResponsable()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonacionResumidaDTO> obtenerPorId(
            @PathVariable Long id,
            @RequestAttribute(name = TokenInterceptor.USUARIO_ID, required = false) String usuarioId,
            @RequestAttribute(name = TokenInterceptor.ROL, required = false) String rol) {
        DonacionResumidaDTO donacion = this.donacionService.obtenerPorId(id);
        donanteService.donanteVisible(donacion.donanteId(), usuarioId, rol); // un donante, solo las suyas (403)
        return ResponseEntity.ok(donacion);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DonacionResumidaDTO> actualizarParcial(@PathVariable Long id, @RequestBody PatchDonacionDTO patchData) {
        DonacionResumidaDTO actualizada = this.donacionService.actualizarParcial(id, patchData);
        return ResponseEntity.ok(actualizada);
    }

}