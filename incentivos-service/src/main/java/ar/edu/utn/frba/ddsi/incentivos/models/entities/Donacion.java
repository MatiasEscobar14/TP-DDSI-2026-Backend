package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import lombok.Getter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Donacion {
    private Long id;
    private Donante donante;
    private LocalDate fechaDeDonacion;
    private Integer cantidadDeBienes;
    private List<Categoria> categorias = new ArrayList<>();
    private Boolean entregadaExitosamente;

    public Donacion(Long id,
                    Donante donante,
                    LocalDate fechaDeDonacion,
                    Integer cantidadDeBienes,
                    Boolean entregadaExitosamente) {
        this.id = id;
        this.donante = donante;
        this.fechaDeDonacion = fechaDeDonacion;
        this.cantidadDeBienes = cantidadDeBienes;
        this.entregadaExitosamente = entregadaExitosamente;
    }

    public void agregarCategorias(Categoria ... categorias) {
        this.categorias.addAll(List.of(categorias));
    }
}
