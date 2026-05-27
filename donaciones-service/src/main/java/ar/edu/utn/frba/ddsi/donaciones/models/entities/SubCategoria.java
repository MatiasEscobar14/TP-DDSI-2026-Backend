package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubCategoria {
    private Long id;
    private String nombre;
    private Categoria categoria;
}
