package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Ubicacion;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IUbicacionMapper {
  Ubicacion toUbicacion(UbicacionDTO dto);
  UbicacionDTO toDTO(Ubicacion ubicacion);
}
