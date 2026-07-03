package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import java.util.List;

public record RouteResultWebhookDto(
        String truckId,
        String assignedRouteId,
        String estimatedStartTime,
        String estimatedEndTime,
        double totalDistanceKm,
        double totalDurationMins,
        List<StopWebhookDto> stops
) {}
