package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import java.util.List;

public interface ICamionService {
  List<CamionDTO> obtenerTodos();
  CamionDTO obtenerPorId(Long id);
  CamionDTO crear(CamionCreateDTO dto);
  void eliminar(Long id);
}
