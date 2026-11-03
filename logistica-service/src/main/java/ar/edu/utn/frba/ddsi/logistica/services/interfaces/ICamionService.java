package ar.edu.utn.frba.ddsi.logistica.services.interfaces;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import java.util.List;

public interface ICamionService {
  List<CamionDTO> obtenerTodos();
  CamionDTO obtenerPorId(String id);
  CamionDTO crear(CamionCreateDTO dto);
  void eliminar(String id);
  void eliminarPorPatente(String patente);
}
