package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
public class DonanteMapperTest {

  @Autowired
  private IDonanteMapper donanteMapper;

  @Autowired
  private IContactoMapper contactoMapper;

  @Test
  @DisplayName("Mapear PersonaHumanaCreateDTO a PersonaHumana")
  void dtoToHumana() {

    PersonaHumanaCreateDTO dto = humanaCreateDTO();

    PersonaHumana persona = donanteMapper.dtoToHumana(dto);

    assertEquals("Juan", persona.getNombre());
    assertEquals("Perez", persona.getApellido());
    assertEquals("12345678", persona.getNroDocumento());
    assertEquals(TipoDoc.DNI, persona.getTipoDocumento());

    assertEquals(2, persona.getContactos().size());
    assertNull(persona.getUsuarioId());
  }

  @Test
  @DisplayName("Mapear PersonaHumana a PersonaHumanaDTO")
  void humanaToDTO() {

    PersonaHumana persona = humana();

    PersonaHumanaDTO dto = donanteMapper.humanaToDTO(persona);

    assertEquals("Juan", dto.nombre());
    assertEquals("Perez", dto.apellido());
    assertEquals("12345678", dto.nroDocumento());

    assertEquals(2, dto.contactos().size());
  }

  @Test
  @DisplayName("Actualizar PersonaHumana ignorando nulls")
  void updateHumanaIgnoraNulls() {

    PersonaHumana persona = humana();

    PersonaHumanaUpdateDTO dto =
        new PersonaHumanaUpdateDTO(
            "Carlos",
            null,
            null,
            null,
            null
        );

    donanteMapper.updateHumana(dto, persona);

    assertEquals("Carlos", persona.getNombre());

    // NO debe pisarse
    assertEquals("Perez", persona.getApellido());
    assertEquals("12345678", persona.getNroDocumento());
  }

  @Test
  @DisplayName("Mapear PersonaJuridicaCreateDTO a PersonaJuridica")
  void dtoToJuridica() {

    PersonaJuridicaCreateDTO dto = juridicaCreateDTO();

    PersonaJuridica persona = donanteMapper.dtoToJuridica(dto);

    assertEquals("Empresa SRL", persona.getRazonSocial());
    assertEquals(TipoOrganizacion.EMPRESA, persona.getTipoOrganizacion());
    assertEquals(Rubro.TECNOLOGIA, persona.getRubro());

    assertEquals(2, persona.getContactos().size());
    assertEquals(1, persona.getRepresentantes().size());
    assertNull(persona.getUsuarioId());
  }

  @Test
  @DisplayName("Mapear PersonaJuridica a PersonaJuridicaDTO")
  void juridicaToDTO() {

    PersonaJuridica persona = juridica();

    PersonaJuridicaDTO dto = donanteMapper.juridicaToDTO(persona);

    assertEquals("Empresa SRL", dto.razonSocial());
    assertEquals("30712345678", dto.nroDocumento());

    assertEquals(2, dto.contactos().size());
    assertEquals(1, dto.representantes().size());
  }

  @Test
  @DisplayName("Actualizar PersonaJuridica ignorando nulls")
  void updateJuridicaIgnoraNulls() {

    PersonaJuridica persona = juridica();

    PersonaJuridicaUpdateDTO dto =
        new PersonaJuridicaUpdateDTO(
            "Nueva Empresa",
            null,
            null,
            null
        );

    donanteMapper.updateJuridica(dto, persona);

    assertEquals("Nueva Empresa", persona.getRazonSocial());

    // NO debe pisarse
    assertEquals(TipoOrganizacion.EMPRESA, persona.getTipoOrganizacion());
  }

  @Test
  @DisplayName("Mapear ContactoDTO a Contacto")
  void dtoToContacto() {

    ContactoDTO dto =
        new ContactoDTO(
            "mail@test.com",
            TipoContacto.CORREO,
            true
        );

    Contacto contacto = contactoMapper.toContacto(dto);

    assertEquals(TipoContacto.CORREO, contacto.getTipoContacto());
    assertEquals("mail@test.com", contacto.getDetalle());
  }

  @Test
  @DisplayName("Mapear RepresentanteDTO a Representante")
  void dtoToRepresentante() {

    RepresentanteDTO dto =
        new RepresentanteDTO(
            "Juan",
            "Perez",
            "CEO",
            "1122334455"
        );

    Representante representante = donanteMapper.dtoToRepresentante(dto);

    assertEquals("Juan", representante.getNombre());
    assertEquals("Perez", representante.getApellido());
    assertEquals("CEO", representante.getCargo());
  }

  // HELPERS

  private PersonaHumanaCreateDTO humanaCreateDTO() {

    return new PersonaHumanaCreateDTO(
        "Juan",
        "Perez",
        LocalDate.of(1990, 1, 1),
        TipoDoc.DNI,
        "12345678",
        Genero.MASCULINO,
        contactos()
    );
  }

  private PersonaJuridicaCreateDTO juridicaCreateDTO() {

    return new PersonaJuridicaCreateDTO(
        "Empresa SRL",
        TipoOrganizacion.EMPRESA,
        Rubro.TECNOLOGIA,
        TipoDoc.CUIT,
        "30712345678",
        contactos(),
        representantesDTO()
    );
  }

  private PersonaHumana humana() {

    PersonaHumana persona = new PersonaHumana();

    persona.setNombre("Juan");
    persona.setApellido("Perez");
    persona.setTipoDocumento(TipoDoc.DNI);
    persona.setNroDocumento("12345678");
    persona.setGenero(Genero.MASCULINO);
    persona.setFechaDeNacimiento(LocalDate.of(1990, 1, 1));

    persona.setContactos(
        contactos().stream()
            .map(contactoMapper::toContacto)
            .toList()
    );

    return persona;
  }

  private PersonaJuridica juridica() {

    PersonaJuridica persona = new PersonaJuridica();

    persona.setRazonSocial("Empresa SRL");
    persona.setTipoDocumento(TipoDoc.CUIT);
    persona.setNroDocumento("30712345678");
    persona.setTipoOrganizacion(TipoOrganizacion.EMPRESA);
    persona.setRubro(Rubro.TECNOLOGIA);

    persona.setContactos(
        contactos().stream()
            .map(contactoMapper::toContacto)
            .toList()
    );

    persona.setRepresentantes(
        representantesDTO().stream()
            .map(donanteMapper::dtoToRepresentante)
            .toList()
    );

    return persona;
  }

  private List<ContactoDTO> contactos() {
    return List.of(
        new ContactoDTO(
            "empresa@test.com",
            TipoContacto.CORREO,
            true
        ),
        new ContactoDTO(
            "1122334455",
            TipoContacto.WHATSAPP,
            false
        )
    );
  }

  private List<RepresentanteDTO> representantesDTO() {

    return List.of(
        new RepresentanteDTO(
            "Juan",
            "Perez",
            "CEO",
            "1122334455"
        )
    );
  }

}
