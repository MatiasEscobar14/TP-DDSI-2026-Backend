package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.RutaCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
@Mapper(componentModel = "spring", uses = IEntregaMapper.class)
public interface IRutaMapper {

  @Mapping(target = "id", source = "id")
  @Mapping(target = "camionPatente", source = "camionAsignado.patente")
  RutaDTO toDTO(Ruta ruta);

  @Mapping(target = "entregaIds", source = "idEntregas")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "camionAsignado", ignore = true)
  @Mapping(target = "entregas", ignore = true)
  @Mapping(target = "fechaPlanificacion", ignore = true)
  @Mapping(target = "enCurso", constant = "false")
  Ruta toRuta(RutaCreateDTO dto);
}