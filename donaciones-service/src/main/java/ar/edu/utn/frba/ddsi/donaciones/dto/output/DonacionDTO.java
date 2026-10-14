package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import java.time.LocalDateTime;
import java.util.List;

public record DonacionDTO(
    Long id,
    Long subcategoriaId,
    SubCategoriaDTO subCategoria,
    String descripcion,
    List<BienDTO> bienes,
    String nombreDonante,
    EstadoDonacion estado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaUltimaModificacion,
    List<HistorialEstadoDonacionDTO> historialEstados,
    EntidadAsignadaDTO entidadAsignada
) {}
