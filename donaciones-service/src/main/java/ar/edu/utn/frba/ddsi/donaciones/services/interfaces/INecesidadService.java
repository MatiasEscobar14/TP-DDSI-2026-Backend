package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import java.util.List;

public interface INecesidadService {
  List<NecesidadDTO> obtenerTodas();
  NecesidadDTO obtenerPorId(Long id);
  NecesidadDTO crear(NecesidadCreateDTO dto);
  NecesidadDTO actualizar(Long id, NecesidadUpdateDTO dto);
  void eliminar(Long id);
}
