package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record RutaDTO(
        String id,
        @JsonProperty("truckId")  String camionPatente,
        List<EntregaDTO> entregas,
        Boolean enCurso
){}
