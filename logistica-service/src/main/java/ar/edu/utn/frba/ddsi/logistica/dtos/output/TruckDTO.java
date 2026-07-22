package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TruckDTO(
        String truckId,
        @JsonProperty("weightCapacityKg") Double weightCapacityKg,
        @JsonProperty("volumeCapacityM3") Double volumeCapacityM3) {
}
