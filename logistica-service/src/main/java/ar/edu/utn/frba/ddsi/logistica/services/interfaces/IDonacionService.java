package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.events.dto.RegistroDonacionEvent;

public interface IDonacionService {
    void registrarDonacion(RegistroDonacionEvent registroDonacionEvent);
}
