package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import java.util.List;

public record RegistroDonacionInputDTO(
        Long id,
        Long donanteId,
        List<DonacionInputDTO> donaciones
) {
}
