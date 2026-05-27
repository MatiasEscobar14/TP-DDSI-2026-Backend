package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import java.util.List;

public interface ICategoriaController {
  List<CategoriaDTO> obtenerTodas();
  CategoriaDTO obtenerPorId(Long id);
  CategoriaDTO crear(CategoriaCreateDTO dto);
  CategoriaDTO actualizar(Long id, CategoriaUpdateDTO dto);
  void eliminar(Long id);
}
