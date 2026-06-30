package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.enums.Unidad;
import lombok.Data;

@Data
public class Bien {

    private String descripcion;
    private Integer cantidad;
    private Unidad unidad;
}
