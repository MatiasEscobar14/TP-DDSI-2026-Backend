package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.BienCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.BienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadAsignadaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = ISubCategoriaMapper.class,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface IDonacionMapper {

  //DONACION
  @Mapping(target = "bienes", ignore = true)
  Donacion toDonacion(DonacionCreateDTO dto);

  @Mapping(target = "nombreDonante", expression = "java(mapNombreDonante(donacion))")
  @Mapping(target = "subcategoriaId", source = "subCategoria.id")
  DonacionDTO toDTO(Donacion donacion);

  @Mapping(target = "donanteId", expression = "java(mapDonanteId(registroDonacion))")
  RegistroDonacionDTO toDTO(RegistroDonacion registroDonacion);

  //BIEN
  Bien toBien(BienCreateDTO dto);

  @Mapping(target = "subCategoria", expression = "java(mapSubCategoria(bien.getSubCategoria()))")
  @Mapping(target = "categoria", expression = "java(mapCategoria(bien.getSubCategoria()))")
  @Mapping(target = "fotoUrl", source = "foto.link")
  BienDTO toDTO(Bien bien);

  //ENTIDAD ASIGNADA
  @Mapping(target = "ciudad", source = "ubicacion.ciudad")
  @Mapping(target = "provincia", source = "ubicacion.provincia")
  @Mapping(target = "latitud", source = "ubicacion.latitud")
  @Mapping(target = "longitud", source = "ubicacion.longitud")
  EntidadAsignadaDTO toEntidadAsignadaDTO(EntidadBeneficiaria entidad);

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

  default Long mapDonanteId(RegistroDonacion registroDonacion) {

    if (registroDonacion.getDonanteHumano() != null) {
      return registroDonacion.getDonanteHumano().getId();
    }

    if (registroDonacion.getDonanteJuridico() != null) {
      return registroDonacion.getDonanteJuridico().getId();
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
