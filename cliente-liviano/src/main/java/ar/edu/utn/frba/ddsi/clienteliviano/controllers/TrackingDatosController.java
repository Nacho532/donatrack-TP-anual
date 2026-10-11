package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SeguimientoRutaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/tracking/datos")
public class TrackingDatosController {

    private final LogisticaClientService logisticaClientService;
    private final Long entidadActualId;
    private final Long donanteActualId;

    public TrackingDatosController(LogisticaClientService logisticaClientService,
                                   @Value("${cliente.entidad-actual-id}") Long entidadActualId,
                                   @Value("${cliente.donante-actual-id}") Long donanteActualId) {
        this.logisticaClientService = logisticaClientService;
        this.entidadActualId = entidadActualId;
        this.donanteActualId = donanteActualId;
    }

    @GetMapping("/entidad")
    public List<CamionEnRutaDTO> entidad() {
        return logisticaClientService.obtenerCamionesEnRutaHacia(entidadActualId);
    }

    @GetMapping("/donante")
    public List<CamionEnRutaDTO> donante() {
        return logisticaClientService.obtenerEntregasActivasDelDonante(donanteActualId);
    }
    @GetMapping("/rutas/{rutaId}")
    public List<CamionEnRutaDTO> ruta(@PathVariable String rutaId) {
        SeguimientoRutaDTO s = logisticaClientService.obtenerSeguimiento(rutaId);
        if (s == null || !s.enCurso()) {
            return List.of();
        }
        SeguimientoRutaDTO.UbicacionDTO u = s.ubicacionActual();
        return List.of(new CamionEnRutaDTO(
                s.rutaId(), null, s.camionPatente(), null, null, 0,
                (int) Math.round(s.avance() * 100),
                u == null ? null : u.latitud(),
                u == null ? null : u.longitud(),
                u == null ? null : u.velocidad(),
                u == null ? null : u.fechaHora()));
    }
    @GetMapping("/admin")
    public List<CamionEnRutaDTO> admin() {
        return logisticaClientService.obtenerTodasLasRutasActivas();
    }
}