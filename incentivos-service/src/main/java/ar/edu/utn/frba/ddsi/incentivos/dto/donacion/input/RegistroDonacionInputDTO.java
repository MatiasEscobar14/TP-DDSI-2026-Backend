package ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input;

import java.util.List;

public record RegistroDonacionInputDTO(
        Long id,
        Long donanteId,
        List<DonacionInputDTO> donaciones
) {
}
