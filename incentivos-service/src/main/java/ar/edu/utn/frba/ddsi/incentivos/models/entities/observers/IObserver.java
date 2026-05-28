package ar.edu.utn.frba.ddsi.incentivos.models.entities.observers;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;

public interface IObserver {
    void serNotificadoPorCumplimientoMision(Donante donante, String mision);
    void serNotificadoPorCambioCategoria(Donante donante, String categoria);
}
