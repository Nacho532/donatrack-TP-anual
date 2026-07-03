package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PlanRouteWebhookPayload(
        @JsonProperty("event_id") String eventId,
        @JsonProperty("event_type") String eventType,
        @JsonProperty("request_id") String requestId,
        String timestamp,
        PlanningResultWebhookDto data,
        RoutingErrorWebhookDto error
) {}
