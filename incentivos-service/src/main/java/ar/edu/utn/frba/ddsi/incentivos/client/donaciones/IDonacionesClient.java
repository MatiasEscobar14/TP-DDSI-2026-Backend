package ar.edu.utn.frba.ddsi.incentivos.client.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;

public interface IDonacionesClient {
    RegistroDonacionInputDTO obtenerRegistroDonacionPorId(Long id);
}
