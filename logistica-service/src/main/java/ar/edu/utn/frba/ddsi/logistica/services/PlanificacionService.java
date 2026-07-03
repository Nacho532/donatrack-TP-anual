package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.planificador.PlanRouteWebhookPayload;

public interface PlanificacionService {
    String planificarRutasDelDia();
    void procesarResultadoPlanificacion(PlanRouteWebhookPayload payload);
}
