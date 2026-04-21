package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Estado;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
public class Bien {
    @Setter
    private String descripcion;
    private String foto;
    private Categoria categoria;
    private Estado estado;
    private LocalDate fecVenc;
    @Setter
    private Unidad unidad;
    @Setter
    private Integer cantidad;

    public Bien(String descripcion,
                Unidad unidad,
                Integer cantidad){
        this.descripcion = descripcion;
        this.unidad = unidad;
        this.cantidad = cantidad;
    }
}
