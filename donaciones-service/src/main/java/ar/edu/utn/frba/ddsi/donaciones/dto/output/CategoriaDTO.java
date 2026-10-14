package ar.edu.utn.frba.ddsi.donaciones.dto.output;

public record CategoriaDTO(
    Long id,
    String nombre,
    boolean requiereEstado,
    boolean perecedera
) {}
