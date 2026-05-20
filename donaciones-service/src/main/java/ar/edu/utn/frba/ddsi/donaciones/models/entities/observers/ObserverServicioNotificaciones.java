package ar.edu.utn.frba.ddsi.donaciones.models.entities.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;

public class ObserverServicioNotificaciones implements  IObserver {
    @Override
    public void serNotificadoPorInactividad(PersonaHumana donante) {
        // TODO
    }

    @Override
    public void serNotificadoPorInactividad(PersonaJuridica donante) {
        // TODO
    }

    @Override
    public void serNotificadoPorAsignacion(EntidadBeneficiaria entidad, Donacion donacion) {
        // TODO
    }

    @Override
    public void serNotificadoPorAsignacion(PersonaHumana donante, Donacion donacion) {
        // TODO
    }

    @Override
    public void serNotificadoPorAsignacion(PersonaJuridica donante, Donacion donacion) {
        // TODO
    }
}
