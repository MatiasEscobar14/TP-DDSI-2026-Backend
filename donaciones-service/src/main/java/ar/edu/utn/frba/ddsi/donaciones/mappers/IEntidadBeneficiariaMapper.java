package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = {IContactoMapper.class, IUbicacionMapper.class}, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface IEntidadBeneficiariaMapper {

  // usuarioId lo asigna el service desde el token, no desde el body
  @Mapping(target = "usuarioId", ignore = true)
  EntidadBeneficiaria toEntidadBeneficiaria(EntidadCreateDTO dto);

  void updateEntidadBeneficiaria(EntidadUpdateDTO dto, @MappingTarget EntidadBeneficiaria entidad);

  @Mapping(target = "necesidadesPendientes", expression = "java(mapNecesidadesPendientes(entidad))")
  @Mapping(target = "necesidadesCompletadas", expression = "java(mapNecesidadesCompletadas(entidad))")
  @Mapping(target = "donacionesUltimoTrimestre", expression = "java(mapDonacionesUltimoTrimestre(entidad))")
  EntidadDTO toDTO(EntidadBeneficiaria entidad);

  // HELPERS

  default Integer mapNecesidadesPendientes(EntidadBeneficiaria entidad) {
    return entidad.getNecesidadesPendientes().size();
  }

  default Integer mapNecesidadesCompletadas(EntidadBeneficiaria entidad) {
    return entidad.getNecesidadesCompletadas().size();
  }

  default Integer mapDonacionesUltimoTrimestre(EntidadBeneficiaria entidad) {
    return entidad.cantidadDonacionesUltimoTrimestre();
  }
}
