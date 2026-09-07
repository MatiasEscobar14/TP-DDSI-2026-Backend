package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;


import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("completitud")
public class Completitud extends Mision {
    @Getter @Transient
    private List<Categoria> categoriasDonadas = new ArrayList<>();

    public Completitud() {
        setNombre("completitud");
        setCantidadNecesaria(2);
    }

    @Override
    public void procesarDonacion(Donacion donacion) {
        /*donacion.getCategorias().stream()
                .filter(categoria -> !categoriasDonadas.contains(categoria))
                .forEach(categoriasDonadas::add);

        if(getCompletada() == misionCompletada()){
            setFechaDeCompletada(LocalDateTime.now());
        }*/
    }



    @Override
    public Boolean misionCompletada() {
        return categoriasDonadas.size() >= getCantidadNecesaria();
    }

    @Override
    public int distanciaAlObjetivo() {
        return getCantidadNecesaria() - categoriasDonadas.size();
    }

    @Override
    public Insignia otorgarInsignia() {
        return new Insignia("Completitud",
                "Insignia otorgada por completar la mision 'Completitud'");
    }
}