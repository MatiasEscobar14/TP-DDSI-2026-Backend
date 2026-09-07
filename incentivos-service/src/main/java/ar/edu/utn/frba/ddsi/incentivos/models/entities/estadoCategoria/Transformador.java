package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.HabilDonador;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@DiscriminatorValue("transformador")
public class Transformador extends EstadoCategoria {

    public Transformador() {
        super("Transformador");
        setMisionesNecesarias(List.of(
                new HabilDonador()
        ));
    }

    @Override
    public void actualizarEstado(Donante donante) {
        this.setFechaDeNivelMaximo(LocalDateTime.now());
    }
}
