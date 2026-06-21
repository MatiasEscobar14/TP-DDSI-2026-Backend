package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class Foto {
    private String link;
    private String descripcion;
    private String tamanio;
    private String extension;
    private LocalDateTime fechaDeCarga;
}
