package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;

import lombok.Data;

@Data
public class Ubicacion {
    private String direccion;
    private String latitud;
    private String longitud;
}
