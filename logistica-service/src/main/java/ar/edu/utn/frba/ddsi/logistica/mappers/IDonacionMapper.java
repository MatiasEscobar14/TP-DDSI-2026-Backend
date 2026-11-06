package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.BienInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", imports = EstadoDonacion.class)
public interface IDonacionMapper {
    default List<Donacion> toDomain(RegistroDonacionInputDTO registro, Donante donante) {
        return registro.donaciones().stream()
                .map(dto -> toDomain(dto, donante))
                .toList();
    }

    @Mapping(target = "idDonacion", source = "dto.id")
    @Mapping(target = "bienes", source = "dto.bienes")
    @Mapping(target = "donante", source = "donante")
    @Mapping(target = "entidadDestino", ignore = true) // queda en null
    @Mapping(target = "estado", expression = "java(EstadoDonacion.EN_DEPOSITO)")
    Donacion toDomain(DonacionInputDTO dto, Donante donante);

    @Mapping(target = "cantidad", ignore = true) // TODO: mapear cuando se agregue al DTO
    @Mapping(target = "unidad", ignore = true)   // TODO: mapear cuando se agregue al DTO
    Bien toDomain(BienInputDTO dto);
}
