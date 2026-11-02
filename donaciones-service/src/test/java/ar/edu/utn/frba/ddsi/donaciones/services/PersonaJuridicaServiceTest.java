package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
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

  @Mock
  private IAutenticacionClient autenticacionClient;

  @Mock
  private DonacionesEventPublisher donacionesEventPublisher;

  @InjectMocks
  private PersonaJuridicaService service;

  private static final Long USUARIO_ID = 10L;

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

    service.crear(dto, USUARIO_ID);

    verify(repository).save(persona);
  }

  @Test
  @DisplayName("Registrar presencialmente persona jurídica crea usuario con contraseña por defecto y publica evento")
  void registrarPresencialmentePersonaJuridica() {

    PersonaJuridicaCreateDTO dto = createDTO();
    PersonaJuridica persona = new PersonaJuridica("Empresa SRL", TipoDoc.CUIT, "30712345678");
    UsuarioRegistradoDTO usuarioRegistrado = new UsuarioRegistradoDTO(USUARIO_ID, "empresa@test.com", "DONANTE_JURIDICO");

    when(repository.findByNroDocumento("30712345678")).thenReturn(Optional.empty());
    when(mapper.dtoToJuridica(dto)).thenReturn(persona);
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class))).thenReturn(usuarioRegistrado);
    when(mapper.juridicaToDTO(persona)).thenReturn(mock(PersonaJuridicaDTO.class));

    service.registrarPresencialmente(dto);

    assertEquals(USUARIO_ID, persona.getUsuarioId());
    verify(repository).save(persona);
    verify(donacionesEventPublisher).publicarBienvenidaDonante(
        eq("Empresa SRL"),
        any(),
        eq(USUARIO_ID),
        eq("empresa@test.com"),
        eq("asd123")
    );
  }

  @Test
  @DisplayName("Crear persona jurídica con documento duplicado")
  void crearDocumentoDuplicado() {

    PersonaJuridicaCreateDTO dto = createDTO();

    when(repository.findByNroDocumento("30712345678"))
        .thenReturn(Optional.of(new PersonaJuridica()));

    BusinessException exception = assertThrows(
        BusinessException.class,
        () -> service.crear(dto, USUARIO_ID)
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

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));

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

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));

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

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));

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

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));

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

  @Test
  @DisplayName("Crear persona jurídica guarda el usuario del token")
  void crearPersonaJuridicaGuardaUsuario() {

    PersonaJuridicaCreateDTO dto = createDTO();
    PersonaJuridica persona = new PersonaJuridica();

    when(repository.findByNroDocumento("30712345678")).thenReturn(Optional.empty());
    when(mapper.dtoToJuridica(dto)).thenReturn(persona);

    service.crear(dto, USUARIO_ID);

    assertEquals(USUARIO_ID, persona.getUsuarioId());
  }

  @Test
  @DisplayName("Crear persona jurídica para un usuario que ya tiene una")
  void crearPersonaJuridicaUsuarioConPersona() {

    PersonaJuridicaCreateDTO dto = createDTO();

    when(repository.findByNroDocumento("30712345678")).thenReturn(Optional.empty());
    when(repository.existsByUsuarioId(USUARIO_ID)).thenReturn(true);

    assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));
    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Listar personas jurídicas de un usuario")
  void listarPersonasJuridicasDeUnUsuario() {

    when(repository.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(new PersonaJuridica()));
    when(mapper.juridicaToDTO(any(PersonaJuridica.class))).thenReturn(mock(PersonaJuridicaDTO.class));

    List<PersonaJuridicaDTO> resultado = service.obtenerTodas(USUARIO_ID);

    assertEquals(1, resultado.size());
    verify(repository, never()).findAll();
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
