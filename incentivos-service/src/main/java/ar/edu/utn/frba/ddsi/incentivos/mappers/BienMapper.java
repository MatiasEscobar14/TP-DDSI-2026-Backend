package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.BienInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Bien;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BienMapper {
    Bien toDomain(BienInputDTO dto);
}
