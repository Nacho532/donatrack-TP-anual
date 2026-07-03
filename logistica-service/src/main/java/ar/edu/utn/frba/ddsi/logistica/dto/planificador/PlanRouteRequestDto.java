package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import java.util.List;

public record PlanRouteRequestDto(
        String requestId,
        TimeWindowDto timeWindow,
        WarehouseDto warehouse,
        List<DeliveryDto> deliveries,
        List<TruckDto> trucks
) {}
