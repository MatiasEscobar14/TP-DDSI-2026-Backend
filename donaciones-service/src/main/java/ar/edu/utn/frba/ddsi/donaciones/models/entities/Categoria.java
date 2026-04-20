package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.Data;

import java.util.List;

@Data
public class Categoria {
    private String nombre;
    private List<SubCategoria> subCategorias;
}
