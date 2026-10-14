package ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.ArrayList;
import java.util.Optional;


@Getter @Setter
@Entity @DiscriminatorValue("COLABORADOR")
public class Colaborador extends ProgresoCategoria {
    public Colaborador() {
        this.misionesNecesarias = new ArrayList<>();
    }
    @Override
    protected Optional<ProgresoCategoria> siguiente() {
        return Optional.of(new Sostenedor());
    }
    @Override public String getNombreCategoria() { return "Colaborador"; }
}

