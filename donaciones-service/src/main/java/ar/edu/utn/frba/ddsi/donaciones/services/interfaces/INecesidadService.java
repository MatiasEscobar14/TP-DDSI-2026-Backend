package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import java.util.List;

public interface INecesidadService {
  NecesidadDTO crearNecesidad(Long entidadId, NecesidadCreateDTO dto);
  List<NecesidadDTO> obtenerTodas();
  NecesidadDTO obtenerPorId(Long id);
  NecesidadDTO actualizar(Long id, NecesidadUpdateDTO dto);
  void eliminar(Long id);

  List<NecesidadDTO> obtenerPorEntidad(Long idEntidad);
  NecesidadDTO obtenerPorEntidadYId(Long idEntidad, Long idNecesidad);
  NecesidadDTO actualizarPorEntidad(Long idEntidad, Long idNecesidad, NecesidadUpdateDTO dto);
  void eliminarPorEntidad(Long idEntidad, Long idNecesidad);

  void reiniciarNecesidadesRecurrentesVencidas();
}
