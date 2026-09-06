package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.DonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = BienMapper.class)
public interface DonacionMapper {
    @Mapping(target = "donante", ignore = true)
    @Mapping(target = "subcategoria", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "entregadaExitosamente", ignore = true)
    Donacion toDomain(DonacionInputDTO dto);
}
