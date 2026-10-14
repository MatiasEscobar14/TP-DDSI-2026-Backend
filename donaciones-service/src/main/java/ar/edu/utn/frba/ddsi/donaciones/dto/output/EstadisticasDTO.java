package ar.edu.utn.frba.ddsi.donaciones.dto.output;

public record EstadisticasDTO(
    long donacionesTotales,
    long donacionesEntregadas,
    long donacionesEsteMes,
    long donantes,
    long entidadesBeneficiarias
) {}