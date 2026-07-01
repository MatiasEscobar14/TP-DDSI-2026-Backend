package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import java.time.LocalDateTime;

public record FotoDTO(
    String path,
    String descripcion,
    String tamanio,
    String extension,
    LocalDateTime fechaDeCarga
){}
