package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoDoc;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.PersonaHumanaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PersonaHumanaServiceTest {

  @Mock
  private IPersonaHumanaRepository repository;

  @Mock
  private IDonanteMapper mapper;

  @Mock
  private IAutenticacionClient autenticacionClient;

  @Mock
  private DonacionesEventPublisher donacionesEventPublisher;

  @InjectMocks
  private PersonaHumanaService service;

  private static final Long USUARIO_ID = 10L;

  @Test
  @DisplayName("Crear persona humana correctamente")
  void crearPersonaHumanaCorrectamente() {

    PersonaHumanaCreateDTO dto = createDTO();

    PersonaHumana persona = new PersonaHumana();

    when(repository.findByNroDocumento("12345678"))
        .thenReturn(Optional.empty());

    when(mapper.dtoToHumana(dto)).thenReturn(persona);

    when(mapper.humanaToDTO(any(PersonaHumana.class)))
        .thenReturn(mock(PersonaHumanaDTO.class));

    service.crear(dto, USUARIO_ID);

    verify(repository).save(persona);
  }

  @Test
  @DisplayName("Registrar presencialmente persona humana crea usuario con contraseña por defecto y publica evento")
  void registrarPresencialmentePersonaHumana() {

    PersonaHumanaCreateDTO dto = createDTO();
    PersonaHumana persona = new PersonaHumana("Juan", TipoDoc.DNI, "12345678");
    persona.setApellido("Perez");
    UsuarioRegistradoDTO usuarioRegistrado = new UsuarioRegistradoDTO(USUARIO_ID, "juan@mail.com", "DONANTE_HUMANO");

    when(repository.findByNroDocumento("12345678")).thenReturn(Optional.empty());
    when(mapper.dtoToHumana(dto)).thenReturn(persona);
    when(autenticacionClient.registrarUsuario(any(RegistroUsuarioClientDTO.class))).thenReturn(usuarioRegistrado);
    when(mapper.humanaToDTO(persona)).thenReturn(mock(PersonaHumanaDTO.class));

    service.registrarPresencialmente(dto);

    assertEquals(USUARIO_ID, persona.getUsuarioId());
    verify(repository).save(persona);
    verify(donacionesEventPublisher).publicarBienvenidaDonante(
        eq("Juan Perez"),
        any(),
        eq(USUARIO_ID),
        eq("juan@mail.com"),
        eq("asd123")
    );
  }

  @Test
  @DisplayName("Crear persona humana con documento duplicado")
  void crearPersonaHumanaDocumentoDuplicado() {

    PersonaHumanaCreateDTO dto = createDTO();

    when(repository.findByNroDocumento("12345678"))
        .thenReturn(Optional.of(new PersonaHumana()));

    assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));
  }

  @Test
  @DisplayName("Crear persona humana sin correo")
  void crearPersonaHumanaSinCorreo() {

    PersonaHumanaCreateDTO dto = new PersonaHumanaCreateDTO(
        "Juan",
        "Perez",
        LocalDate.of(1990,1,1),
        TipoDoc.DNI,
        "12345678",
        Genero.MASCULINO,
        List.of(
            new ContactoDTO(
                "1122334455",
                TipoContacto.WHATSAPP,
                true
            )
        )
    );

    when(repository.findByNroDocumento("12345678"))
        .thenReturn(Optional.empty());

    assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));
  }

  @Test
  @DisplayName("Crear persona humana con contactos duplicados")
  void crearPersonaHumanaConContactosDuplicados() {

    PersonaHumanaCreateDTO dto = new PersonaHumanaCreateDTO(
        "Juan",
        "Perez",
        LocalDate.of(1990,1,1),
        TipoDoc.DNI,
        "12345678",
        Genero.MASCULINO,
        List.of(
            new ContactoDTO(
                "juan@mail.com",
                TipoContacto.CORREO,
                true
            ),
            new ContactoDTO(
                "juan@mail.com",
                TipoContacto.CORREO,
                true
            )
        )
    );

    when(repository.findByNroDocumento("12345678"))
        .thenReturn(Optional.empty());

    assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));
  }

  @Test
  @DisplayName("Actualizar persona humana correctamente")
  void actualizarPersonaHumanaCorrectamente() {

    PersonaHumana persona = new PersonaHumana();

    when(repository.findById(1L))
        .thenReturn(Optional.of(persona));

    when(mapper.humanaToDTO(any(PersonaHumana.class)))
        .thenReturn(mock(PersonaHumanaDTO.class));

    PersonaHumanaUpdateDTO dto =
        new PersonaHumanaUpdateDTO(
            "Pedro",
            "Gomez",
            null,
            null,
            contactosValidos()
        );

    service.actualizar(1L, dto);

    verify(mapper).updateHumana(dto, persona);
    verify(repository).save(persona);
  }

  @Test
  @DisplayName("Actualizar persona inexistente")
  void actualizarPersonaInexistente() {

    when(repository.findById(1L))
        .thenReturn(Optional.empty());

    PersonaHumanaUpdateDTO dto =
        new PersonaHumanaUpdateDTO(
            "Pedro",
            null,
            null,
            null,
            null
        );

    assertThrows(ResourceNotFoundException.class, () -> service.actualizar(1L, dto));
  }

  @Test
  @DisplayName("Eliminar persona humana correctamente")
  void eliminarPersonaHumanaCorrectamente() {

    PersonaHumana persona = new PersonaHumana();

    when(repository.findById(1L))
        .thenReturn(Optional.of(persona));

    service.eliminar(1L);

    verify(repository).delete(persona);
  }

  @Test
  @DisplayName("Eliminar persona inexistente")
  void eliminarPersonaInexistente() {

    when(repository.findById(1L))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.eliminar(1L));
  }

  @Test
  @DisplayName("Obtener persona humana por id")
  void obtenerPersonaHumanaPorId() {

    PersonaHumana persona = new PersonaHumana();

    when(repository.findById(1L))
        .thenReturn(Optional.of(persona));

    when(mapper.humanaToDTO(persona))
        .thenReturn(mock(PersonaHumanaDTO.class));

    PersonaHumanaDTO resultado = service.obtenerPorId(1L);

    assertNotNull(resultado);
  }

  @Test
  @DisplayName("Listar personas humanas")
  void listarPersonasHumanas() {

    when(repository.findAll())
        .thenReturn(List.of(
            new PersonaHumana(),
            new PersonaHumana()
        ));

    when(mapper.humanaToDTO(any(PersonaHumana.class)))
        .thenReturn(mock(PersonaHumanaDTO.class));

    List<PersonaHumanaDTO> resultado =
        service.obtenerTodas(null);

    assertEquals(2, resultado.size());
  }

  @Test
  @DisplayName("Crear persona humana guarda el usuario del token")
  void crearPersonaHumanaGuardaUsuario() {

    PersonaHumanaCreateDTO dto = createDTO();
    PersonaHumana persona = new PersonaHumana();

    when(repository.findByNroDocumento("12345678")).thenReturn(Optional.empty());
    when(mapper.dtoToHumana(dto)).thenReturn(persona);

    service.crear(dto, USUARIO_ID);

    assertEquals(USUARIO_ID, persona.getUsuarioId());
  }

  @Test
  @DisplayName("Crear persona humana para un usuario que ya tiene una")
  void crearPersonaHumanaUsuarioConPersona() {

    PersonaHumanaCreateDTO dto = createDTO();

    when(repository.findByNroDocumento("12345678")).thenReturn(Optional.empty());
    when(repository.existsByUsuarioId(USUARIO_ID)).thenReturn(true);

    assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));
    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Listar personas humanas de un usuario")
  void listarPersonasHumanasDeUnUsuario() {

    when(repository.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(new PersonaHumana()));
    when(mapper.humanaToDTO(any(PersonaHumana.class))).thenReturn(mock(PersonaHumanaDTO.class));

    List<PersonaHumanaDTO> resultado = service.obtenerTodas(USUARIO_ID);

    assertEquals(1, resultado.size());
    verify(repository, never()).findAll();
  }

  // HELPERS

  private PersonaHumanaCreateDTO createDTO() {

    return new PersonaHumanaCreateDTO(
        "Juan",
        "Perez",
        LocalDate.of(1990,1,1),
        TipoDoc.DNI,
        "12345678",
        Genero.MASCULINO,
        contactosValidos()
    );
  }

  private List<ContactoDTO> contactosValidos() {

    return List.of(
        new ContactoDTO(
            "juan@mail.com",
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
}
