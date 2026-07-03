package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.planificador.PlanRouteWebhookPayload;

import java.util.List;

public interface PlanificacionService {
    List<String> planificarRutasDelDia();
    void procesarResultadoPlanificacion(PlanRouteWebhookPayload payload);
}
