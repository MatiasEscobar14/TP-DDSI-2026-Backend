package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import java.util.List;

public record PlanningResultDto(
        List<RouteResultDto> routes,
        List<UnassignedDeliveryDto> unassignedDeliveries
) {}
