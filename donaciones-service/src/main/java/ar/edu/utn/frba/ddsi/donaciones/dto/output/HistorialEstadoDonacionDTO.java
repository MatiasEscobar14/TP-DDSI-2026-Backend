package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import java.time.LocalDateTime;

public record HistorialEstadoDonacionDTO(
    EstadoDonacion estadoAnterior,
    EstadoDonacion estadoNuevo,
    LocalDateTime fechaCambio,
    String observacion,
    String usuarioResponsable
){}
