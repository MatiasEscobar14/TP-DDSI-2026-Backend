package ar.edu.utn.frba.ddsi.donaciones.dto.output;

public record SubCategoriaDTO(
    Long id,
    String nombre,
    Long categoriaId,
    String categoriaNombre
) {}
