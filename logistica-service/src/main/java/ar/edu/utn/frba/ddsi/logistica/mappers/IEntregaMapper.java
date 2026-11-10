package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.FotoDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.HistorialEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.HistorialEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IEntregaMapper {

  @Mapping(target = "idEntrega", source = "id")
  @Mapping(target = "idDonacion", source = "donacion.idDonacion")
  @Mapping(target = "idCamion", source = "camionResponsable.id")
  EntregaDTO toDTO(Entrega entrega);

  FotoDTO toFotoDTO(Foto foto);

  @Mapping(target = "idCamion", source = "camionResponsable.id")
  HistorialEstadoEntregaDTO toHistorialDTO(HistorialEstadoEntrega historial);
}