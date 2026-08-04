package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ICamionMapper {

    @Mapping(target = "idCamion", ignore = true)
    Camion toEntityFromCreate(CamionCreateDTO dto);

    // Este es para cuando quieras convertir un DTO completo (ej: actualización)
    Camion toEntity(CamionDTO dto);

    // Convierte la Entidad al DTO para el frontend
    CamionDTO toDTO(Camion camion);

    void updateCamion(CamionDTO dto, @MappingTarget Camion camion);
}