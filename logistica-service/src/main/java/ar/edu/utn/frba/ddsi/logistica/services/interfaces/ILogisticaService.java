package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;

public interface ILogisticaService {
    void recibirUbicacion(String camionId, UbicacionInputDTO ubicacion);
}
