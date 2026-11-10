package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import java.util.List;

public record RutaCreateDTO(
    String idCamion,
    List<String> idEntregas
){}
