package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.interfaces.TipoMision;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class Mision {
    private String nombre;
    private Date fechaOtorgamiento;
    private Integer puntosOtorgados;
    private TipoMision tipo;

    public void calcularPuntos(List<Donacion> donaciones){
        this.puntosOtorgados = this.tipo.calcularPuntos(donaciones);
    }

    public void cambiarTipo(TipoMision tipo){
        this.tipo = tipo;
    }
}
