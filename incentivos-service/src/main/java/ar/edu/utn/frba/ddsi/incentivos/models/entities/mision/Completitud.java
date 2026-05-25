package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;


import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Completitud implements Mision {
    private Boolean completada;
    private int cantidadDeCategoriasNecesarias;
    private List<Categoria> categoriasDonadas = new ArrayList<>();

    public Completitud(int cantidadDeCategoriasNecesarias) {
        this.completada = false;
        this.cantidadDeCategoriasNecesarias = cantidadDeCategoriasNecesarias;
    }

    @Override
    public void procesarDonacion(Donacion donacion) {
        donacion.getCategorias().stream()
                .filter(categoria -> !categoriasDonadas.contains(categoria))
                .forEach(categoriasDonadas::add);

        this.completada = misionCompletada();
    }



    @Override
    public Boolean misionCompletada() {
        return categoriasDonadas.size() >= cantidadDeCategoriasNecesarias;
    }

    @Override
    public Integer distanciaAlObjetivo() {
        return cantidadDeCategoriasNecesarias - categoriasDonadas.size();
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Completitud", LocalDate.now(),
                "Insignia otorgada por completar la mision 'Completitud'");
    }
}