package ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input;

import java.time.LocalDateTime;
import java.util.List;

public record DonacionInputDTO(
        Long id,
        List<BienInputDTO> bienes,
        String estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaUltimaModificacion
){
}
