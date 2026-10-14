package ar.edu.utn.frba.ddsi.donaciones.dto.output;

public record ActividadMensualDTO(
    int anio,
    int mes,
    long donaciones,
    long entregadas
) {}