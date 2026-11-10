package ar.edu.utn.frba.ddsi.logistica.client;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO;
import java.util.List;

public interface IDonacionesClient {
    RegistroDonacionInputDTO obtenerRegistroDonacionPorId(Long id);

    List<DonacionPlanificacionDTO> obtenerDonacionesAsignadas();
}
