package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import java.util.List;

public record RouteResultDto(
        String truckId,
        String assignedRouteId,
        String estimatedStartTime,
        String estimatedEndTime,
        Double totalDistanceKm,
        Integer totalDurationMins,
        List<StopDto> stops
) {
}
