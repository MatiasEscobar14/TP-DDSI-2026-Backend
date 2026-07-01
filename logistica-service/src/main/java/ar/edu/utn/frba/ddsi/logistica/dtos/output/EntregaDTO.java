package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import java.time.LocalDateTime;
import java.util.List;

public record EntregaDTO(
    Long idEntrega,
    Long idDonacion,
    EstadoEntrega estado,
    Long idCamion,
    LocalDateTime fechaInicioTraslado,
    LocalDateTime fechaEntrega,
    List<FotoDTO> fotos,
    List<HistorialEstadoEntregaDTO> historialEstados
){}
