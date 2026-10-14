package ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Optional;


@Getter @Setter
@Entity
@DiscriminatorValue("SOSTENEDOR")
public class Sostenedor extends ProgresoCategoria {

    public Sostenedor() {
        this.misionesNecesarias = new ArrayList<>();
    }
    @Override
    protected Optional<ProgresoCategoria> siguiente() {
        return Optional.of(new Transformador());
    }
    @Override public String getNombreCategoria() { return "Sostenedor"; }
}

