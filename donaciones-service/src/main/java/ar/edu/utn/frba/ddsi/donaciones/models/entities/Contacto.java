package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import lombok.Data;

@Data
public class Contacto {
    private String detalle;
    private TipoContacto tipoContacto;
    private Boolean esPredeterminado;

    public Contacto(String detalle, TipoContacto tipoContacto){
        this.detalle = detalle.trim();
        this.tipoContacto = tipoContacto;
    }
}
