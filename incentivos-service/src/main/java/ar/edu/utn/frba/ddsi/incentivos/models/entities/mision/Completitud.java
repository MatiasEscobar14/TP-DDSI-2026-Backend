package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;


import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Completitud implements Mision {
    private final String nombre = "Completitud";
    private Boolean completada;
    private LocalDateTime fechaDeCompletada;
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

        if(completada = misionCompletada()){
            this.fechaDeCompletada = LocalDateTime.now();
        }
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
        return new Insignia("Completitud",
                "Insignia otorgada por completar la mision 'Completitud'");
    }
}