package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.HabilDonador;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.List;

@Getter @Setter
@Entity
@DiscriminatorValue("colaborador")
public class Colaborador extends EstadoCategoria {

    public Colaborador() {
        super("Colaborador");
        setMisionesNecesarias(List.of(
                new HabilDonador()
        ));
    }

    @Override
    public void actualizarEstado(Donante donante) {
        EstadoCategoria sostenedor = new Sostenedor();
        donante.setEstadoCategoria(sostenedor);
        donante.registrarEvento(new CambioCategoriaDomainEvent(donante, sostenedor.getNombre()));
    }
}
