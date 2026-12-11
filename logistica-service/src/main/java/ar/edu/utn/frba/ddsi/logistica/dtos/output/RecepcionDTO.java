package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import java.time.LocalDateTime;
import java.util.List;

// Datos públicos de una recepción confirmada
public record RecepcionDTO(
    Long idDonacion,
    LocalDateTime fechaEntrega,
    List<String> fotos
){}
