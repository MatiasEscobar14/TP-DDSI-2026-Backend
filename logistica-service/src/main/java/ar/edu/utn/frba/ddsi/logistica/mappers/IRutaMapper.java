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
  @Mapping(target = "camionId", source = "camionAsignado.id")
  @Mapping(target = "camionCodigo", source = "camionAsignado.codigo")
  @Mapping(target = "paradas", source = "entregas")
  RutaDTO toDTO(Ruta ruta);

  @Mapping(target = "orden", source = "ordenParada")
  @Mapping(target = "idEntrega", source = "id")
  @Mapping(target = "idDonacion", source = "donacion.idDonacion")
  @Mapping(target = "entidadBeneficiariaId", source = "donacion.entidadDestino.idEntidad")
  @Mapping(target = "entidadBeneficiaria", source = "donacion.entidadDestino.razonSocial")
  @Mapping(target = "direccion", source = "donacion.entidadDestino.ubicacion.direccion")
  @Mapping(target = "latitud", source = "donacion.entidadDestino.ubicacion.latitud")
  @Mapping(target = "longitud", source = "donacion.entidadDestino.ubicacion.longitud")
  ar.edu.utn.frba.ddsi.logistica.dtos.output.ParadaDTO toParada(ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega entrega);

  @Mapping(target = "entregaIds", source = "idEntregas")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "camionAsignado", ignore = true)
  @Mapping(target = "entregas", ignore = true)
  @Mapping(target = "fechaPlanificacion", ignore = true)
  @Mapping(target = "enCurso", constant = "false")
  Ruta toRuta(RutaCreateDTO dto);
}