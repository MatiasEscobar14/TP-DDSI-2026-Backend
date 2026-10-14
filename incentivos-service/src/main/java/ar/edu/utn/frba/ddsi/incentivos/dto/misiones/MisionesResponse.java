package ar.edu.utn.frba.ddsi.incentivos.dto.misiones;

import java.time.LocalDateTime;

public record MisionesResponse(
        Long misionId,
        String nombre,
        EstadoMision estado,
        Integer progresoActual,
        LocalDateTime fechaInicio,
        LocalDateTime fechaCompletada
) {}
