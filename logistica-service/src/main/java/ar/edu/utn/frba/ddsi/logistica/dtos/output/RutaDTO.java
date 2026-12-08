package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record RutaDTO(
        String id,
        @JsonProperty("truckId")  String camionPatente,
        List<EntregaDTO> entregas,
        Boolean enCurso,
        String camionId,
        String camionCodigo,
        String conductor,
        String estado,
        java.time.LocalDateTime fechaPlanificacion,
        java.time.LocalDateTime fechaInicio,
        List<ParadaDTO> paradas
){
    public RutaDTO(String id, String camionPatente, List<EntregaDTO> entregas, Boolean enCurso) {
        this(id, camionPatente, entregas, enCurso, null, null, null, null, null, null, null);
    }
}
