package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;

import ar.edu.utn.frba.ddsi.logistica.models.enums.TipoContacto;
import lombok.Data;

@Data
public class Contacto {
    private TipoContacto tipoContacto;
    private String detalle;
    private Boolean predeterminado;
}
