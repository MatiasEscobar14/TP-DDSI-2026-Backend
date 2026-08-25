package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.time.LocalDateTime;
import java.util.List;

public record RegistroDonacionDTO(
        Long id,
        List<DonacionDTO> donaciones
) {}
