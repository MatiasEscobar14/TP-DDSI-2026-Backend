package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = DonacionMapper.class)
public interface RegistroDonacionMapper {
    @Mapping(target = "donante", ignore = true)
    RegistroDonacion toDomain(RegistroDonacionInputDTO dto);
}
