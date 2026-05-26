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

@Mapper(componentModel = "spring")
public interface IDonacionMapper {

  Donacion toEntity(DonacionCreateDTO dto);

  @Mapping(target = "nombreDonante", expression = "java(mapNombreDonante(donacion))")
  @Mapping(target = "representante", expression = "java(mapRepresentante(donacion.getRepresentante()))")
  DonacionDTO toDTO(Donacion donacion);

  Bien toEntity(BienCreateDTO dto);

  @Mapping(target = "subCategoria", expression = "java(mapSubCategoria(bien.getSubCategoria()))")
  BienDTO toDTO(Bien bien);

  void updateDonacion(DonacionUpdateDTO dto, @MappingTarget Donacion donacion);

  // HELPERS

  default String mapNombreDonante(Donacion donacion) {

    if (donacion.getDonanteHumano() != null) {
      return donacion.getDonanteHumano().getNombre();
    }

    if (donacion.getDonanteJuridico() != null) {
      return donacion.getDonanteJuridico().getRazonSocial();
    }

    return null;
  }

  default String mapRepresentante(Representante representante) {

    if (representante == null) {
      return null;
    }

    return representante.getNombre() + " " + representante.getApellido();
  }

  default String mapSubCategoria(SubCategoria subCategoria) {

    if (subCategoria == null) {
      return null;
    }

    return subCategoria.getNombre();
  }

}
