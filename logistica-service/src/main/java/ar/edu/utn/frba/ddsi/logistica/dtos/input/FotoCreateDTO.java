package ar.edu.utn.frba.ddsi.logistica.dtos.input;

public record FotoCreateDTO(
    String path,

    String descripcion,

    String tamanio,

    String extension
){}
