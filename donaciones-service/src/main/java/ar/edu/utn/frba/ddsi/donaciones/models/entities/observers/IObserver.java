package ar.edu.utn.frba.ddsi.donaciones.models.entities.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;

public interface IObserver {
    void serNotificadoPorInactividad(PersonaHumana donante);
    void serNotificadoPorInactividad(PersonaJuridica donante);
    void serNotificadoPorAsignacion(EntidadBeneficiaria entidad, Donacion donacion);
    void serNotificadoPorAsignacion(PersonaHumana donante, Donacion donacion);
    void serNotificadoPorAsignacion(PersonaJuridica donante, Donacion donacion);
}
