package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.MetricasGeneralesResponse;
import ar.edu.utn.frba.ddsi.incentivos.services.MetricasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Información agregada para evaluar la evolución general del sistema (persona administradora). */
@RestController
public class MetricasController {

    private final MetricasService metricasService;

    public MetricasController(MetricasService metricasService) {
        this.metricasService = metricasService;
    }

    @GetMapping("/incentives-service/metricas")
    public MetricasGeneralesResponse generales(@RequestParam(required = false) Integer meses) {
        return metricasService.generales(meses);
    }
}
