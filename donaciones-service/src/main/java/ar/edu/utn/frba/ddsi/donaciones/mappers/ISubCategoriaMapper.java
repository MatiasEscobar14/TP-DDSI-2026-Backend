package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ISubCategoriaMapper {
  SubCategoria toSubCategoria(SubCategoriaCreateDTO dto);

  @Mapping(target = "categoriaId", source = "categoria.id")
  @Mapping(target = "categoriaNombre", expression = "java(mapCategoriaNombre(subCategoria.getCategoria()))")
  SubCategoriaDTO toDTO(SubCategoria subCategoria);

  void updateSubCategoria(SubCategoriaUpdateDTO dto, @MappingTarget SubCategoria subCategoria);

  //HELPERS

  default String mapCategoriaNombre(Categoria categoria) {
    return categoria != null ? categoria.getNombre() : null;
  }
}
