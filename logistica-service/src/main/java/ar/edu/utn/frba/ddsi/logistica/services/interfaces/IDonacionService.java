package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent;

public interface IDonacionService {
    void registrarDonacion(CambioEstadoDonacionEvent cambioEstadoDonacionEvent);
}
