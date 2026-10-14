package ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;


@Getter @Setter
@Entity
@DiscriminatorValue("TRANSFORMADOR")
public class Transformador extends ProgresoCategoria {

    public Transformador() { this.misionesNecesarias = new ArrayList<>(); }

    @Override protected Optional<ProgresoCategoria> siguiente() {
        if (fechaDeNivelMaximo == null) {
            fechaDeNivelMaximo = LocalDateTime.now();
        }
        return Optional.empty();
    }
    @Override public String getNombreCategoria() { return "Transformador"; }
}

