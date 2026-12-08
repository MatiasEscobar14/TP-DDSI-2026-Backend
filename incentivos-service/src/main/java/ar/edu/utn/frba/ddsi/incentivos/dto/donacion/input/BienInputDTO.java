package ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input;

public record BienInputDTO(
        Long id,
        String descripcion,
        Integer cantidad
) {
    public BienInputDTO(Long id, String descripcion) {
        this(id, descripcion, null);
    }
}
