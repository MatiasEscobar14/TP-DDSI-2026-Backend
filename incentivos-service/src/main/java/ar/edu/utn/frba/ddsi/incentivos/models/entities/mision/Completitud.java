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
    private final String nombre = "Completitud";
    private Boolean completada;
    private int cantidadNecesaria;
    private List<Categoria> categoriasDonadas = new ArrayList<>();

    public Completitud(int cantidadNecesaria) {
        this.completada = false;
        this.cantidadNecesaria = cantidadNecesaria;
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
        return categoriasDonadas.size() >= cantidadNecesaria;
    }

    @Override
    public int distanciaAlObjetivo() {
        return cantidadNecesaria - categoriasDonadas.size();
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Completitud", LocalDate.now(),
                "Insignia otorgada por completar la mision 'Completitud'");
    }
}