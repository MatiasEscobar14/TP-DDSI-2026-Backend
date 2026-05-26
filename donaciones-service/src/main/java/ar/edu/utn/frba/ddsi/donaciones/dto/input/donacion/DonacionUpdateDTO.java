package ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion;

public record DonacionUpdateDTO(
    String descripcion,
    Long representanteId
) {}