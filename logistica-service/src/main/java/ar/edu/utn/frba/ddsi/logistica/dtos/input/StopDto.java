package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record StopDto(
        Integer stopNumber,
        String deliveryCode,
        String estimatedArrivalTime
) {
}
