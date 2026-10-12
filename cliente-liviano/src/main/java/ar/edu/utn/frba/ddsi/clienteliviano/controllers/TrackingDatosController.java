package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.CamionEnRutaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SeguimientoRutaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.LogisticaClientService;
import ar.edu.utn.frba.ddsi.clienteliviano.services.SesionUsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/tracking/datos")
public class TrackingDatosController {

    private final LogisticaClientService logisticaClientService;
    private final SesionUsuarioService sesionUsuarioService;

    public TrackingDatosController(LogisticaClientService logisticaClientService,
                                   SesionUsuarioService sesionUsuarioService) {
        this.logisticaClientService = logisticaClientService;
        this.sesionUsuarioService = sesionUsuarioService;
    }

    @GetMapping("/entidad")
    public List<CamionEnRutaDTO> entidad() {
        return logisticaClientService.obtenerCamionesEnRutaHacia(sesionUsuarioService.usuarioId());
    }

    @GetMapping("/donante")
    public List<CamionEnRutaDTO> donante() {
        return logisticaClientService.obtenerEntregasActivasDelDonante(sesionUsuarioService.usuarioId());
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
