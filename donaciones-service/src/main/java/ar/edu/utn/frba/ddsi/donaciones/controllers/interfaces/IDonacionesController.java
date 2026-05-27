package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import java.util.List;

public interface IDonacionesController {
    List<DonacionDTO> obtenerTodas();
    DonacionDTO obtenerPorId(Long id);
    DonacionDTO crear(DonacionCreateDTO dto);
    DonacionDTO actualizar(Long id, DonacionUpdateDTO dto);
    void eliminar(Long id);
}

