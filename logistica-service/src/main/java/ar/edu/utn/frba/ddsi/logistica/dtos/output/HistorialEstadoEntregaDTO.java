package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import java.time.LocalDateTime;

public record HistorialEstadoEntregaDTO(
    EstadoEntrega estadoAnterior,
    EstadoEntrega estadoNuevo,
    LocalDateTime fechaCambio,
    String observacion,
    String usuarioResponsable,
    String idCamion
){}
