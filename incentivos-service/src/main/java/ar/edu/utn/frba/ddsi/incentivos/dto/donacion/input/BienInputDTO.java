package ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input;

public record BienInputDTO(
        Long id,
        String descripcion,
        String categoria,
        String subCategoria
) {
}
