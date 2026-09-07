package ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input;

import java.time.LocalDateTime;
import java.util.List;

public record DonacionInputDTO(
        Long id,
        List<BienInputDTO> bienes,
        Long subcategoriaId,
        LocalDateTime fechaCreacion
){
}
