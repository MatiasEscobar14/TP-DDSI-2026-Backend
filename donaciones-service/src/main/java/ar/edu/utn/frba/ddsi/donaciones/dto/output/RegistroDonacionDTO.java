package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.util.List;

public record RegistroDonacionDTO(
        Long id,
        Long donanteId,
        List<DonacionDTO> donaciones
) {}
