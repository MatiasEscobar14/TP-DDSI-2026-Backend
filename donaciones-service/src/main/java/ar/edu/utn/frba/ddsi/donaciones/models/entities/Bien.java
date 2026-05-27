package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bien {
    private Long id;
    private String descripcion;
    private Foto foto;
    private SubCategoria subCategoria;
    private Boolean estaUsado;
    private LocalDate fechaVencimiento;
    private Unidad unidad;
    private Integer cantidad;

    public Bien(String descripcion,
                Unidad unidad,
                Integer cantidad){
        this.descripcion = descripcion;
        this.unidad = unidad;
        this.cantidad = cantidad;
    }
}
