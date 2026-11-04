package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
@Mapper(componentModel = "spring")
public interface ICamionMapper {

    @Mapping(target = "id", ignore = true)
    Camion toEntityFromCreate(CamionCreateDTO dto);

    @Mapping(target = "id", source = "idCamion")
    @Mapping(target = "conductor", source = "chofer")
    Camion toEntity(CamionDTO dto);

    @Mapping(target = "idCamion", source = "id")
    @Mapping(target = "chofer", source = "conductor") // <-- Cruza conductor de la entidad a chofer del DTO
    @Mapping(target = "latitud", source = "ubicacionActual.latitud")
    @Mapping(target = "longitud", source = "ubicacionActual.longitud")
    CamionDTO toDTO(Camion camion);

    @Mapping(target = "id", ignore = true)
    void updateCamion(CamionDTO dto, @MappingTarget Camion camion);
}
