package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DeliveryDto(
        String deliveryCode,
        double latitude,
        double longitude,
        String address,
        @JsonProperty("WeightKg") double weightKg,
        @JsonProperty("VolumeM3") double volumeM3
) {}
