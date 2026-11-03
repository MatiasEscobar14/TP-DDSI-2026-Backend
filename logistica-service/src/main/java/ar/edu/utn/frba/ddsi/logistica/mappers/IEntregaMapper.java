package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.FotoDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IEntregaMapper {
  @Mapping(target = "idEntrega", expression = "java(entrega.getId() != null ? entrega.getId().toString() : null)")
  @Mapping(target = "idDonacion", expression = "java(entrega.getDonacion() != null ? String.valueOf(entrega.getDonacion().getIdDonacion()) : null)")
  @Mapping(target = "descripcionDonacion", expression = "java(entrega.getDonacion() != null ? \"Donación #\" + entrega.getDonacion().getIdDonacion() : \"Sin descripción\")") // O el campo real de descripción si lo tienes en Donacion
  @Mapping(target = "idCamion", expression = "java(entrega.getCamionResponsable() != null && entrega.getCamionResponsable().getId() != null ? entrega.getCamionResponsable().getId().toString() : null)")
  @Mapping(target = "camionPatente", source = "camionResponsable.patente")
  EntregaDTO toDTO(Entrega entrega);

  FotoDTO toFotoDTO(Foto foto);
}