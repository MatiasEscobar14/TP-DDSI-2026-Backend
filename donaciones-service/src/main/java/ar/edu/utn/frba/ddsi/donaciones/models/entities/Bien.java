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
    private Unidad unidad;
    private Integer cantidad;
}
