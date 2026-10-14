package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import java.util.List;

public interface IEntidadBeneficiariaService {
  List<EntidadDTO> obtenerTodas(Long usuarioId);
  EntidadDTO obtenerPorId(Long id);
  EntidadDTO crear(EntidadCreateDTO dto, Long usuarioId);
  EntidadDTO actualizar(Long id, EntidadUpdateDTO dto);
  void eliminar(Long id);
}
