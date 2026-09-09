package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import java.time.LocalDateTime;

public record UbicacionCamionDTO(
        String camionId,
        String direccion,
        Double latitud,
        Double longitud,
        LocalDateTime fechaHora) {}
