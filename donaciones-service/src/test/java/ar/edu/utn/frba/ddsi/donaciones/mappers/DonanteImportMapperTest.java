package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

public class DonanteImportMapperTest {

  private IDonanteImportMapper mapper = Mappers.getMapper(IDonanteImportMapper.class);

  @Test
  @DisplayName("Mapear correctamente persona humana con contactos")
  void mapearPersonaHumanaConContactos() {
    RegistroDonanteDTO dto = dtoHumanoValido();

    PersonaHumana humana = mapper.toHumana(dto);

    assertEquals("Juan Perez", humana.getNombre());
    assertEquals("12345678", humana.getNroDocumento());
    assertEquals(2, humana.getContactos().size());

    assertTrue(
        humana.getContactos().stream()
            .anyMatch(c -> c.getTipoContacto() == TipoContacto.CORREO
                && c.getDetalle().equals("juan@mail.com"))
    );

    assertTrue(
        humana.getContactos().stream()
            .anyMatch(c -> c.getTipoContacto() == TipoContacto.WHATSAPP
                && c.getDetalle().equals("1123456789"))
    );
  }

  @Test
  @DisplayName("Mapear correctamente persona juridica con contactos")
  void mapearPersonaJuridicaConContactos() {
    RegistroDonanteDTO dto = dtoJuridicoValido();

    PersonaJuridica juridica = mapper.toJuridica(dto);

    assertEquals("Empresa SRL", juridica.getRazonSocial());
    assertEquals("30233456789", juridica.getNroDocumento());
    assertEquals(2, juridica.getContactos().size());

    assertTrue(
        juridica.getContactos().stream()
            .anyMatch(c -> c.getTipoContacto() == TipoContacto.CORREO
                && c.getDetalle().equals("empresa@mail.com"))
    );

    assertTrue(
        juridica.getContactos().stream()
            .anyMatch(c -> c.getTipoContacto() == TipoContacto.WHATSAPP
                && c.getDetalle().equals("1199999999"))
    );
  }




  // DTO HELPERS

  private RegistroDonanteDTO dtoBase() {
    return new RegistroDonanteDTO();
  }

  private RegistroDonanteDTO dtoHumanoValido() {
    RegistroDonanteDTO dto = dtoBase();
    dto.setTipoPersona("HUMANA");
    dto.setTipoDocumento("DNI");
    dto.setDocumento("12345678");
    dto.setNombreORazonSocial("Juan Perez");
    dto.setEmail("juan@mail.com");
    dto.setTelefono("1123456789");
    return dto;
  }

  private RegistroDonanteDTO dtoJuridicoValido() {
    RegistroDonanteDTO dto = dtoBase();
    dto.setTipoPersona("JURIDICA");
    dto.setTipoDocumento("CUIT");
    dto.setDocumento("30233456789");
    dto.setNombreORazonSocial("Empresa SRL");
    dto.setEmail("empresa@mail.com");
    dto.setTelefono("1199999999");
    return dto;
  }

}
