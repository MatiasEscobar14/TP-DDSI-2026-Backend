package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IEntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.EntidadBeneficiariaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class EntidadBeneficiariaServiceTest {

  @Mock
  private IEntidadBeneficiariaRepository repository;

  @Mock
  private IEntidadBeneficiariaMapper mapper;

  @InjectMocks
  private EntidadBeneficiariaService service;

  private static final Long USUARIO_ID = 10L;

  @Test
  @DisplayName("Crear entidad beneficiaria correctamente")
  void crearEntidad() {

    EntidadCreateDTO dto = createDTO();

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    when(mapper.toEntidadBeneficiaria(dto)).thenReturn(entidad);

    when(mapper.toDTO(any())).thenReturn(mock(EntidadDTO.class));

    service.crear(dto, USUARIO_ID);

    verify(repository).save(entidad);

    assertNotNull(entidad.getFechaCreacion());
    assertNotNull(entidad.getFechaUltimaModificacion());
  }

  @Test
  @DisplayName("Crear entidad sin correo")
  void crearEntidadSinCorreo() {

    EntidadCreateDTO dto =
        new EntidadCreateDTO(
            "Comedor",
            ubicacionDTO(),
            List.of(
                new ContactoDTO(
                    "1122334455",
                    TipoContacto.WHATSAPP,
                    true
                )
            )
        );

    assertThrows(BusinessException.class,() -> service.crear(dto, USUARIO_ID));
  }

  @Test
  @DisplayName("Crear entidad con contactos duplicados")
  void crearEntidadConContactosDuplicados() {

    EntidadCreateDTO dto =
        new EntidadCreateDTO(
            "Comedor",
            ubicacionDTO(),
            List.of(
                new ContactoDTO(
                    "mail@test.com",
                    TipoContacto.CORREO,
                    true
                ),
                new ContactoDTO(
                    "mail@test.com",
                    TipoContacto.CORREO,
                    false
                )
            )
        );

    assertThrows(BusinessException.class,() -> service.crear(dto, USUARIO_ID));
  }

  @Test
  @DisplayName("Actualizar entidad correctamente")
  void actualizarEntidad() {

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    when(repository.findById(1L)).thenReturn(Optional.of(entidad));

    when(mapper.toDTO(any())).thenReturn(mock(EntidadDTO.class));

    EntidadUpdateDTO dto =
        new EntidadUpdateDTO(
            "Nuevo Nombre",
            null,
            contactosValidos()
        );

    service.actualizar(1L, dto);

    verify(mapper).updateEntidadBeneficiaria(dto, entidad);

    verify(repository).save(entidad);

    assertNotNull(entidad.getFechaUltimaModificacion());
  }

  @Test
  @DisplayName("Actualizar entidad inexistente")
  void actualizarEntidadInexistente() {

    when(repository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class,
        () -> service.actualizar(1L,
            new EntidadUpdateDTO(
                "Nuevo",
                null,
                null
            )
        )
    );
  }

  @Test
  @DisplayName("Eliminar entidad correctamente")
  void eliminarEntidad() {

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    when(repository.findById(1L)).thenReturn(Optional.of(entidad));

    service.eliminar(1L);

    verify(repository).delete(entidad);
  }

  @Test
  @DisplayName("Eliminar entidad con donaciones")
  void eliminarEntidadConDonaciones() {

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    entidad.setDonacionesRecibidas(List.of(mock(Donacion.class)));

    when(repository.findById(1L)).thenReturn(Optional.of(entidad));

    assertThrows(BusinessException.class, () -> service.eliminar(1L));
  }

  @Test
  @DisplayName("Obtener entidad por id")
  void obtenerEntidadPorId() {

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    when(repository.findById(1L)).thenReturn(Optional.of(entidad));

    when(mapper.toDTO(entidad)).thenReturn(mock(EntidadDTO.class));

    EntidadDTO resultado = service.obtenerPorId(1L);

    assertNotNull(resultado);
  }

  @Test
  @DisplayName("Listar entidades")
  void listarEntidades() {

    when(repository.findAll())
        .thenReturn(List.of(new EntidadBeneficiaria(), new EntidadBeneficiaria()));

    when(mapper.toDTO(any())).thenReturn(mock(EntidadDTO.class));

    List<EntidadDTO> resultado = service.obtenerTodas(null);

    assertEquals(2, resultado.size());
  }

  @Test
  @DisplayName("Crear entidad guarda el usuario del token")
  void crearEntidadGuardaUsuario() {

    EntidadCreateDTO dto = createDTO();
    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    when(mapper.toEntidadBeneficiaria(dto)).thenReturn(entidad);

    service.crear(dto, USUARIO_ID);

    assertEquals(USUARIO_ID, entidad.getUsuarioId());
  }

  @Test
  @DisplayName("Crear entidad para un usuario que ya tiene una")
  void crearEntidadUsuarioConEntidad() {

    EntidadCreateDTO dto = createDTO();

    when(repository.existsByUsuarioId(USUARIO_ID)).thenReturn(true);

    assertThrows(BusinessException.class, () -> service.crear(dto, USUARIO_ID));
    verify(repository, never()).save(any());
  }

  @Test
  @DisplayName("Listar entidades de un usuario")
  void listarEntidadesDeUnUsuario() {

    when(repository.findByUsuarioId(USUARIO_ID)).thenReturn(List.of(new EntidadBeneficiaria()));
    when(mapper.toDTO(any())).thenReturn(mock(EntidadDTO.class));

    List<EntidadDTO> resultado = service.obtenerTodas(USUARIO_ID);

    assertEquals(1, resultado.size());
    verify(repository, never()).findAll();
  }

  private EntidadCreateDTO createDTO() {
    return new EntidadCreateDTO("Comedor Los Pibes", ubicacionDTO(), contactosValidos());
  }

  private UbicacionDTO ubicacionDTO() {
    return new UbicacionDTO(
        "Argentina",
        "Buenos Aires",
        "CABA",
        "1000",
        "Av Siempre Viva 123",
        null,
        null
    );
  }

  private List<ContactoDTO> contactosValidos() {
    return List.of(
        new ContactoDTO(
            "mail@test.com",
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
