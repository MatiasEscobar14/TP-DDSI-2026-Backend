package ar.edu.utn.frba.ddsi.logistica.client;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.RegistroDonacionInputDTO;

public interface IDonacionesClient {
    RegistroDonacionInputDTO obtenerRegistroDonacionPorId(Long id);
}
