package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import java.util.List;

public interface IEntidadBeneficiariaController {
  List<EntidadDTO> obtenerTodas();
  EntidadDTO obtenerPorId(Long id);
  EntidadDTO crear(EntidadCreateDTO dto);
  EntidadDTO actualizar(Long id, EntidadUpdateDTO dto);
  void eliminar(Long id);

  NecesidadDTO crearNecesidad(Long id, NecesidadCreateDTO dto);
  List<NecesidadDTO> obtenerNecesidades(Long idEntidad);
  NecesidadDTO obtenerNecesidadPorId(Long idEntidad, Long idNecesidad);
  NecesidadDTO actualizarNecesidad(Long idEntidad, Long idNecesidad, NecesidadUpdateDTO dto);
  void eliminarNecesidad(Long idEntidad, Long idNecesidad);
}
