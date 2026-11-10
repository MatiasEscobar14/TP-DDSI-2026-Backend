package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DeliveryDTO(
        String deliveryCode,
        Double latitude,
        Double longitude,
        String address,
        @JsonProperty("WeightKg") Double WeightKg,
        @JsonProperty("VolumeM3") Double VolumeM3) {
}
