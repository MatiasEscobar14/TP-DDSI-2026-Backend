package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.HabilDonador;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.observers.IObserver;

import java.time.LocalDateTime;
import java.util.List;

public class Transformador extends EstadoCategoria {

    //Constructor para test
    public Transformador() {
        super("Transformador");
        setMisionesNecesarias(List.of(
                new HabilDonador(5)
        ));
    }

    @Override
    public void actualizarEstado(Donante donante, List<IObserver> observers) {
        this.setFechaDeNivelMaximo(LocalDateTime.now());
    }
}
