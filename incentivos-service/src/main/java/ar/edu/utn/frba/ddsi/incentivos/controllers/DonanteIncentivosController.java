package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.InsigniaResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MisionesDonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.PerfilPublicoResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.VisibilidadInsigniaRequest;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.incentivos.services.IncentivosService;
import ar.edu.utn.frba.ddsi.incentivos.services.MetricasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API de incentivos de un donante (el id es el de donaciones-service). Las donaciones ya no entran por
 * acá: llegan como eventos por RabbitMQ.
 */
@RestController
@RequestMapping("/incentives-service/donantes/{donanteId}")
public class DonanteIncentivosController {

    private final IncentivosService incentivosService;
    private final MetricasService metricasService;

    public DonanteIncentivosController(IncentivosService incentivosService, MetricasService metricasService) {
        this.incentivosService = incentivosService;
        this.metricasService = metricasService;
    }

    /** Misiones disponibles: las de su categoría, en orden, con progreso y distancia al objetivo. */
    @GetMapping("/misiones")
    public MisionesDonanteResponse misiones(@PathVariable Long donanteId) {
        return incentivosService.misiones(donanteId);
    }

    /** Insignias obtenidas, visibles y ocultas. */
    @GetMapping("/insignias")
    public List<InsigniaResponse> insignias(@PathVariable Long donanteId) {
        return incentivosService.insignias(donanteId);
    }

    /** Mostrar u ocultar una insignia en el perfil: {"visible": true|false}. */
    @PatchMapping("/insignias/{insigniaId}")
    public InsigniaResponse cambiarVisibilidad(@PathVariable Long donanteId, @PathVariable Long insigniaId,
                                               @RequestBody VisibilidadInsigniaRequest request) {
        if (request == null) {
            throw new DatoInvalidoException("Falta el cuerpo: {\"visible\": true|false}.");
        }
        return incentivosService.cambiarVisibilidad(donanteId, insigniaId, request.visible());
    }

    /** Métricas de actividad: período actual y acumulado, comparación mensual, evolución y ranking. */
    @GetMapping("/metricas")
    public MetricasDonanteResponse metricas(@PathVariable Long donanteId,
                                            @RequestParam(required = false) Integer meses) {
        return metricasService.delDonante(donanteId, meses);
    }

    /** Público: la categoría (visible junto al nombre) y las insignias que el donante eligió mostrar. */
    @GetMapping("/publico")
    public PerfilPublicoResponse perfilPublico(@PathVariable Long donanteId) {
        return incentivosService.perfilPublico(donanteId);
    }
}
