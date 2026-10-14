package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.time.LocalDate;

public record BienDTO(
        Long id,
        String descripcion,
        String categoria,
        String subCategoria,
        Boolean estaUsado,
        LocalDate fechaVencimiento,
        String unidad,
        Integer cantidad,
        String fotoUrl
) {}
