package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.BienCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.BienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface IDonacionMapper {

  //DONACION
  @Mapping(target = "bienes", ignore = true)
  Donacion toDonacion(DonacionCreateDTO dto);

  @Mapping(target = "nombreDonante", expression = "java(mapNombreDonante(donacion))")
  DonacionDTO toDTO(Donacion donacion);

  //BIEN
  Bien toBien(BienCreateDTO dto);

  @Mapping(target = "subCategoria", expression = "java(mapSubCategoria(bien.getSubCategoria()))")
  @Mapping(target = "categoria", expression = "java(mapCategoria(bien.getSubCategoria()))")
  BienDTO toDTO(Bien bien);

  void updateDonacion(DonacionUpdateDTO dto, @MappingTarget Donacion donacion);

  // HELPERS

  default String mapNombreDonante(Donacion donacion) {

    if (donacion.getDonanteHumano() != null) {
      return (donacion.getDonanteHumano().getNombre() + donacion.getDonanteHumano().getApellido());
    }

    if (donacion.getDonanteJuridico() != null) {
      return donacion.getDonanteJuridico().getRazonSocial();
    }

    return null;
  }

  default String mapSubCategoria(SubCategoria subCategoria) {

    if (subCategoria == null) {
      return null;
    }

    return subCategoria.getNombre();
  }

  default String mapCategoria(SubCategoria subCategoria) {
    if (subCategoria == null || subCategoria.getCategoria() == null) {
      return null;
    }

    return subCategoria.getCategoria().getNombre();
  }

}
