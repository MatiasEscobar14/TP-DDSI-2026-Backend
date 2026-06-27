package ar.edu.utn.frba.ddsi.logistica.dtos.output;

public record EntregaDTO(
        Long id,
        String donacionDescripcion,
        String estado,
        String direccionDestino) {
}
