package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.HabilDonador;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioCategoriaDomainEvent;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@DiscriminatorValue("sostenedor")
public class Sostenedor extends EstadoCategoria {

    public Sostenedor() {
        super("Sostenedor");
        setMisionesNecesarias(List.of(
                new HabilDonador()
        ));
    }

    @Override
    public void actualizarEstado(Donante donante) {
        EstadoCategoria transformador = new Transformador();
        donante.setEstadoCategoria(transformador);
        donante.registrarEvento(new CambioCategoriaDomainEvent(donante, transformador.getNombre()));
    }
}
