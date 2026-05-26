package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import java.time.LocalDateTime;
import java.util.List;

public record DonacionDTO(
    Long id,
    String descripcion,
    List<BienDTO> bienes,
    String nombreDonante,
    String representante,
    EstadoDonacion estado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaUltimaModificacion
) {}
