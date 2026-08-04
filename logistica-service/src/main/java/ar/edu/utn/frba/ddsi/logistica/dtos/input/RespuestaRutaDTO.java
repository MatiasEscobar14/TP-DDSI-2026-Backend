package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record RespuestaRutaDTO(
        String event_id,
        String event_type,
        String request_id,
        String timestamp,
        PlanningResultDto data,
        RoutingErrorDto error
) {}


