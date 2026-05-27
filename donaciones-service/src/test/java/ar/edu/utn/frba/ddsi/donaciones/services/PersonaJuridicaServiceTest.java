package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoOrganizacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.PersonaJuridicaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PersonaJuridicaServiceTest {

  @Mock
  private IPersonaJuridicaRepository repository;

  @Mock
  private IDonanteMapper mapper;

  @InjectMocks
  private PersonaJuridicaService service;

  @Test
  @DisplayName("Crear persona jurídica correctamente")
  void crearPersonaJuridicaCorrectamente() {

    PersonaJuridicaCreateDTO dto = createDTO();

    PersonaJuridica persona = new PersonaJuridica();

    when(repository.findByNroDocumento("30712345678"))
        .thenReturn(Optional.empty());

    when(mapper.dtoToJuridica(dto)).thenReturn(persona);

    when(mapper.juridicaToDTO(any(PersonaJuridica.class)))
        .thenReturn(mock(PersonaJuridicaDTO.class));

    service.crear(dto);

    verify(repository).save(persona);
  }

  @Test
  @DisplayName("Crear persona jurídica con documento duplicado")
  void crearDocumentoDuplicado() {

    PersonaJuridicaCreateDTO dto = createDTO();

    when(repository.findByNroDocumento("30712345678"))
        .thenReturn(Optional.of(new PersonaJuridica()));

    BusinessException exception = assertThrows(
        BusinessException.class,
        () -> service.crear(dto)
    );

    assertEquals(        "Ya existe una persona jurídica con ese documento", exception.getMessage());
  }

  @Test
  @DisplayName("Crear persona jurídica sin correo")
  void crearSinCorreo() {

    PersonaJuridicaCreateDTO dto = new PersonaJuridicaCreateDTO(
        "Empresa SRL",
        TipoOrganizacion.EMPRESA,
        Rubro.TECNOLOGIA,
        TipoDoc.CUIT,
        "30712345678",
        List.of(
            new ContactoDTO(
                "1122443355",
                TipoContacto.WHATSAPP,
                true
            )
        ),
        representantes()
    );

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto));

    assertEquals(        "Debe existir al menos un correo electrónico", exception.getMessage());
  }

  @Test
  @DisplayName("Crear persona jurídica con contactos duplicados")
  void crearConContactosDuplicados() {

    PersonaJuridicaCreateDTO dto = new PersonaJuridicaCreateDTO(
        "Empresa SRL",
        TipoOrganizacion.EMPRESA,
        Rubro.TECNOLOGIA,
        TipoDoc.CUIT,
        "30712345678",
        List.of(
            new ContactoDTO("mail@test.com", TipoContacto.CORREO,true),
            new ContactoDTO("mail@test.com", TipoContacto.CORREO, true)
        ),
        representantes()
    );

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto));

    assertEquals("Existen contactos duplicados", exception.getMessage());
  }

  @Test
  @DisplayName("Crear persona jurídica sin representantes")
  void crearSinRepresentantes() {

    PersonaJuridicaCreateDTO dto = new PersonaJuridicaCreateDTO(
        "Empresa SRL",
        TipoOrganizacion.EMPRESA,
        Rubro.TECNOLOGIA,
        TipoDoc.CUIT,
        "30712345678",
        contactos(),
        List.of()
    );

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto));

    assertEquals("Debe existir al menos un representante", exception.getMessage());
  }

  @Test
  @DisplayName("Crear persona jurídica con representantes duplicados")
  void crearConRepresentantesDuplicados() {

    RepresentanteDTO representante =
        new RepresentanteDTO(
            "Juan",
            "Perez",
            "CEO",
            "1122334455"
        );

    PersonaJuridicaCreateDTO dto = new PersonaJuridicaCreateDTO(
        "Empresa SRL",
        TipoOrganizacion.EMPRESA,
        Rubro.TECNOLOGIA,
        TipoDoc.CUIT,
        "30712345678",
        contactos(),
        List.of(representante, representante)
    );

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto));

    assertEquals("Existen representantes duplicados", exception.getMessage());
  }

  @Test
  @DisplayName("Actualizar persona jurídica correctamente")
  void actualizarPersonaJuridicaCorrectamente() {

    PersonaJuridica persona = new PersonaJuridica();

    when(repository.findById(1L))
        .thenReturn(Optional.of(persona));

    when(mapper.juridicaToDTO(any(PersonaJuridica.class)))
        .thenReturn(mock(PersonaJuridicaDTO.class));

    PersonaJuridicaUpdateDTO dto =
        new PersonaJuridicaUpdateDTO(
            "Nueva Empresa",
            TipoOrganizacion.GUBERNAMENTAL,
            contactos(),
            representantes()
        );

    service.actualizar(1L, dto);

    verify(mapper).updateJuridica(dto, persona);
    verify(repository).save(persona);
  }

  @Test
  @DisplayName("Eliminar persona jurídica correctamente")
  void eliminarPersonaJuridicaCorrectamente() {

    PersonaJuridica persona = new PersonaJuridica();

    when(repository.findById(1L))
        .thenReturn(Optional.of(persona));

    service.eliminar(1L);

    verify(repository).delete(persona);
  }

  @Test
  @DisplayName("Obtener persona jurídica inexistente")
  void obtenerInexistente() {

    when(repository.findById(1L))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId(1L));
  }

  // HELPERS

  private PersonaJuridicaCreateDTO createDTO() {
    return new PersonaJuridicaCreateDTO(
        "Empresa SRL",
        TipoOrganizacion.EMPRESA,
        Rubro.TECNOLOGIA,
        TipoDoc.CUIT,
        "30712345678",
        contactos(),
        representantes()
    );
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

  private List<RepresentanteDTO> representantes() {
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