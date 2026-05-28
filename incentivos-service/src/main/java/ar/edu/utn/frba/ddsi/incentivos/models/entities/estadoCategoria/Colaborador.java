package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.HabilDonador;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.observers.IObserver;

import java.util.List;

public class Colaborador extends EstadoCategoria {

    //Constructor para test
    public Colaborador() {
        super("Colaborador");
        setMisionesNecesarias(List.of(
                new HabilDonador(2)
        ));
    }

    @Override
    public void actualizarEstado(Donante donante, List<IObserver> observers) {
        EstadoCategoria sostenedor = new Sostenedor();
        donante.setEstadoCategoria(sostenedor);
        observers.forEach(o-> o.serNotificadoPorCambioCategoria(donante, sostenedor.getNombre()));
    }
}
