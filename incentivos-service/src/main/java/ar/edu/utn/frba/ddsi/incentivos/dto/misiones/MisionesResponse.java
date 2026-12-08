package ar.edu.utn.frba.ddsi.incentivos.dto.misiones;

import java.time.LocalDateTime;

public record MisionesResponse(
        Long misionId,
        String nombre,
        EstadoMision estado,
        Integer progresoActual,
        LocalDateTime fechaInicio,
        LocalDateTime fechaCompletada,
        Integer objetivo,
        Integer progresoRestante,
        boolean misionActual,
        boolean bloqueada,
        String categoriaVigente,
        String categoriaMision,
        ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse insignia
) {
    public MisionesResponse(Long misionId, String nombre, EstadoMision estado, Integer progresoActual,
                            LocalDateTime fechaInicio, LocalDateTime fechaCompletada) {
        this(misionId, nombre, estado, progresoActual, fechaInicio, fechaCompletada,
                null, null, estado == EstadoMision.EN_CURSO, estado == EstadoMision.DISPONIBLE,
                null, null, null);
    }
}
