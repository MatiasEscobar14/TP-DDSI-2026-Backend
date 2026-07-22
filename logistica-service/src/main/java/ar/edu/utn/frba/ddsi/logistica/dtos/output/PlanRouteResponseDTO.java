package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.PlanningResultDto;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.RoutingErrorDto;

public record PlanRouteResponseDTO(
        String requestId,
        String status,
        String createdAt,
        String updatedAt,
        PlanningResultDto result,
        RoutingErrorDto error) {
}
