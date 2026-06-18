package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IContactoMapper {
  Contacto toContacto(ContactoDTO dto);
  ContactoDTO toDTO(Contacto contacto);
}
