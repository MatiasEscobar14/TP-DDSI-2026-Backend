package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import java.util.List;

public interface ISubCategoriaService {
  List<SubCategoriaDTO> obtenerTodas();
  List<SubCategoriaDTO> obtenerPorCategoria(Long categoriaId);
  SubCategoriaDTO obtenerPorId(Long id);
  SubCategoriaDTO crear(SubCategoriaCreateDTO dto);
  SubCategoriaDTO actualizar(Long id, SubCategoriaUpdateDTO dto);
  void eliminar(Long id);
}
