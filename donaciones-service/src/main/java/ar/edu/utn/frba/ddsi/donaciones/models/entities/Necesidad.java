package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import lombok.Data;
import lombok.Getter;

@Getter
@Data
public class Necesidad {
    private SubCategoria subCategoria;
    private Integer frecuenciaEnDias;
    private String descripcion;
    private TipoNecesidad tipoNecesidad;
    private Boolean completada;

    private Integer cantidadRequerida;

}
