package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ICamionMapper {

    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "id", ignore = true)
    Camion toEntityFromCreate(CamionCreateDTO dto);


    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "id", source = "idCamion")
    Camion toEntity(CamionDTO dto);


    @Mapping(target = "idCamion", source = "id")
    CamionDTO toDTO(Camion camion);

    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateCamion(CamionDTO dto, @MappingTarget Camion camion);
}