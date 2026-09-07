package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;

public interface IRegistroDonacionService {
    RegistroDonacionDTO obtenerPorId(Long id);
}
