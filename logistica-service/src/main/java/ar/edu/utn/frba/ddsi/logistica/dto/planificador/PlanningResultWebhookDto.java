package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import java.util.List;

public record PlanningResultWebhookDto(
        List<RouteResultWebhookDto> routes,
        List<UnassignedDeliveryWebhookDto> unassignedDeliveries
) {}
