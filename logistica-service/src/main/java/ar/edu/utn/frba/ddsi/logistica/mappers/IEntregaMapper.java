package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.FotoCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.FotoDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IEntregaMapper {

  @Mapping(target = "idDonacion", source = "donacion.idDonacion")
  @Mapping(target = "idCamion", source = "camionResponsable.idCamion")
  EntregaDTO toDTO(Entrega entrega);

  @Mapping(target = "fechaDeCarga", expression = "java(java.time.LocalDateTime.now())")
  Foto toFoto(FotoCreateDTO dto);

  FotoDTO toFotoDTO(Foto foto);
}
