package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import java.util.List;

public interface IEntidadBeneficiariaController {
  List<EntidadDTO> obtenerTodas();
  EntidadDTO obtenerPorId(Long id);
  EntidadDTO crear(EntidadCreateDTO dto);
  EntidadDTO actualizar(Long id, EntidadUpdateDTO dto);
  void eliminar(Long id);
}
