package ar.edu.utn.frba.ddsi.donaciones.models.entities.observers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;

public interface IObserver {
    public void serNotificadoPorInactividad(PersonaHumana donante);
    public void serNotificadoPorInactividad(PersonaJuridica donante);
    public void serNotificadoPorAsignacion(EntidadBeneficiaria entidad, Donacion donacion);
    public void serNotificadoPorAsignacion(PersonaHumana donante, Donacion donacion);
    public void serNotificadoPorAsignacion(PersonaJuridica donante, Donacion donacion);
}
