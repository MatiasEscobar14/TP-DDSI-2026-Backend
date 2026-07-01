package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.events.dto.DonacionRegistradaEvent;

public interface IDonacionService {
    void registrarDonacion(DonacionRegistradaEvent donacionRegistradaEvent);
}
