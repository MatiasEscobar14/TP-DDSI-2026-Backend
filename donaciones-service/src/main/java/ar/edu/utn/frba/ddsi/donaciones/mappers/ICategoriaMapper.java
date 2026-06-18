package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ICategoriaMapper {

  Categoria toCategoria(CategoriaCreateDTO dto);

  CategoriaDTO toDTO(Categoria categoria);

  void updateCategoria(CategoriaUpdateDTO dto, @MappingTarget Categoria categoria);
}
