package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.RutaCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IRutaMapper {

  @Mapping(target = "id", source = "idRuta")
  @Mapping(target = "camionPatente", source = "camionAsignado.patente")
  RutaDTO toDTO(Ruta ruta);

  @Mapping(target = "idRuta", ignore = true)
  @Mapping(target = "camionAsignado", ignore = true)
  @Mapping(target = "entregas", ignore = true)
  @Mapping(target = "fechaDePlanificacion", ignore = true)
  @Mapping(target = "enCurso", constant = "false")
  Ruta toRuta(RutaCreateDTO dto);
}
