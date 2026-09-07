package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.BienCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IRegistroDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.DonacionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class DonacionServiceTest {

  @Mock
  private IDonacionRepository repository;

  @Mock
  private IDonacionMapper mapper;

  @Mock
  private IPersonaHumanaRepository humanaRepository;

  @Mock
  private IPersonaJuridicaRepository juridicaRepository;

  @Mock
  private ISubCategoriaRepository subCategoriaRepository;

  @Mock
  private DonacionesEventPublisher donacionesEventPublisher;

  @Mock
  private IRegistroDonacionRepository registroDonacionRepository;

  @Mock
  private ApplicationEventPublisher applicationEventPublisher;

  // Instancia real: no tiene dependencias y su lógica de separación es la que
  // queremos ejercitar, no simular.
  @Spy
  private SeparadorDonacion separadorDonacion = new SeparadorDonacion();

  @InjectMocks
  private DonacionService service;

  @Test
  @DisplayName("Crear donación correctamente con donante humano")
  void crearDonacionHumanoCorrectamente() {

    DonacionCreateDTO dto = createDTOHumano();

    PersonaHumana humana = new PersonaHumana();
    humana.setId(1L);

    SubCategoria subCategoria = subCategoria();

    when(humanaRepository.findById(1L)).thenReturn(Optional.of(humana));
    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.of(subCategoria));

    when(mapper.toBien(any())).thenReturn(new Bien());

    when(mapper.toDTO(any(RegistroDonacion.class))).thenReturn(mock(RegistroDonacionDTO.class));
    simularPersistenciaDelRegistro();

    service.crear(dto);

    ArgumentCaptor<Donacion> captor = ArgumentCaptor.forClass(Donacion.class);

    verify(repository).save(captor.capture());

    Donacion guardada = captor.getValue();

    assertEquals(EstadoDonacion.EN_DEPOSITO, guardada.getEstado());
    assertEquals(1, guardada.getHistorialEstados().size());
    assertNotNull(guardada.getFechaCreacion());
    assertNotNull(guardada.getFechaUltimaModificacion());
    assertEquals(humana, guardada.getDonanteHumano());
  }

  @Test
  @DisplayName("Cada bien queda apuntando a su donación (dueño de la FK)")
  void bienesQuedanConLaReferenciaALaDonacion() {

    DonacionCreateDTO dto = createDTOHumano();

    PersonaHumana humana = new PersonaHumana();
    humana.setId(1L);

    when(humanaRepository.findById(1L)).thenReturn(Optional.of(humana));
    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.of(subCategoria()));
    when(mapper.toBien(any())).thenReturn(new Bien());
    when(mapper.toDTO(any(RegistroDonacion.class))).thenReturn(mock(RegistroDonacionDTO.class));
    simularPersistenciaDelRegistro();

    service.crear(dto);

    ArgumentCaptor<Donacion> captor = ArgumentCaptor.forClass(Donacion.class);
    verify(repository).save(captor.capture());

    Donacion guardada = captor.getValue();

    assertFalse(guardada.getBienes().isEmpty());
    guardada.getBienes().forEach(bien ->
        assertSame(guardada, bien.getDonacion(),
            "El bien debe referenciar su donación; si no, la FK se persiste en NULL"));
  }

  @Test
  @DisplayName("Crear donación correctamente con donante jurídico")
  void crearDonacionJuridicoCorrectamente() {

    DonacionCreateDTO dto = createDTOJuridico();

    PersonaJuridica juridica = new PersonaJuridica();
    juridica.setId(1L);

    SubCategoria subCategoria = subCategoria();

    when(juridicaRepository.findById(1L)).thenReturn(Optional.of(juridica));
    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.of(subCategoria));

    when(mapper.toBien(any())).thenReturn(new Bien());

    when(mapper.toDTO(any(RegistroDonacion.class))).thenReturn(mock(RegistroDonacionDTO.class));
    simularPersistenciaDelRegistro();

    service.crear(dto);

    verify(repository).save(any(Donacion.class));
  }

  @Test
  @DisplayName("Crear donación sin donante")
  void crearSinDonante() {

    DonacionCreateDTO dto = new DonacionCreateDTO(
        "Descripcion",
        List.of(bienDTO()),
        null,
        null
    );

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto));

    assertEquals("La donación debe tener un donante", exception.getMessage());
  }

  @Test
  @DisplayName("Crear donación con ambos tipos de donante")
  void crearConAmbosDonantes() {

    DonacionCreateDTO dto = new DonacionCreateDTO(
        "Descripcion",
        List.of(bienDTO()),
        1L,
        2L
    );

    BusinessException exception = assertThrows(BusinessException.class, () -> service.crear(dto));

    assertEquals("La donación no puede tener ambos tipos de donante", exception.getMessage());
  }

  @Test
  @DisplayName("Crear donación con persona humana inexistente")
  void crearConHumanoInexistente() {

    DonacionCreateDTO dto = createDTOHumano();

    when(humanaRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.crear(dto));
  }

  @Test
  @DisplayName("Crear donación con subcategoría inexistente")
  void crearConSubcategoriaInexistente() {

    DonacionCreateDTO dto = createDTOHumano();

    PersonaHumana humana = new PersonaHumana();

    when(humanaRepository.findById(1L)).thenReturn(Optional.of(humana));

    when(mapper.toBien(any())).thenReturn(new Bien());

    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.crear(dto));
  }

  @Test
  @DisplayName("Actualizar donación correctamente")
  void actualizarDonacionCorrectamente() {

    Donacion donacion = new Donacion();
    donacion.setId(1L);

    when(repository.findById(1L)).thenReturn(Optional.of(donacion));

    when(mapper.toDTO(any(Donacion.class))).thenReturn(mock(DonacionDTO.class));

    DonacionUpdateDTO dto = new DonacionUpdateDTO("Nueva descripcion");

    service.actualizar(1L, dto);

    verify(mapper).updateDonacion(dto, donacion);
    verify(repository).save(donacion);

    assertNotNull(donacion.getFechaUltimaModificacion());
  }

  @Test
  @DisplayName("Eliminar donación en depósito")
  void eliminarDonacionEnDeposito() {

    Donacion donacion = new Donacion();
    donacion.setEstado(EstadoDonacion.EN_DEPOSITO);

    when(repository.findById(1L)).thenReturn(Optional.of(donacion));

    service.eliminar(1L);

    verify(repository).delete(donacion);
  }

  @Test
  @DisplayName("Eliminar donación fuera de depósito")
  void eliminarDonacionFueraDeposito() {

    Donacion donacion = new Donacion();
    donacion.setEstado(EstadoDonacion.ENTREGADA);

    when(repository.findById(1L)).thenReturn(Optional.of(donacion));

    assertThrows(BusinessException.class, () -> service.eliminar(1L));
  }

  @Test
  @DisplayName("Cambiar estado correctamente")
  void cambiarEstadoCorrectamente() {

    Donacion donacion = new Donacion();
    donacion.setEstado(EstadoDonacion.EN_DEPOSITO);
    donacion.setHistorialEstados(new java.util.ArrayList<>());

    when(repository.findById(1L)).thenReturn(Optional.of(donacion));

    when(mapper.toDTO(any(Donacion.class))).thenReturn(mock(DonacionDTO.class));

    CambioEstadoDonacionDTO dto =
        new CambioEstadoDonacionDTO(
            EstadoDonacion.ASIGNACION_REALIZADA,
            "OK",
            "admin"
        );

    service.cambiarEstado(1L, dto);

    assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, donacion.getEstado());

    assertEquals(1, donacion.getHistorialEstados().size());

    verify(repository).save(donacion);
  }

  @Test
  @DisplayName("Realizar transición inválida")
  void realizarTransicionInvalida() {

    Donacion donacion = new Donacion();
    donacion.setEstado(EstadoDonacion.ENTREGADA);

    when(repository.findById(1L)).thenReturn(Optional.of(donacion));

    CambioEstadoDonacionDTO dto =
        new CambioEstadoDonacionDTO(
            EstadoDonacion.EN_DEPOSITO,
            "volver",
            "admin"
        );

    assertThrows(BusinessException.class, () -> service.cambiarEstado(1L, dto));
  }

  @Test
  @DisplayName("Entrega fallida requiere observación")
  void entregaFallidaRequiereObservacion() {

    Donacion donacion = new Donacion();
    donacion.setEstado(EstadoDonacion.EN_TRASLADO);

    when(repository.findById(1L)).thenReturn(Optional.of(donacion));

    CambioEstadoDonacionDTO dto =
        new CambioEstadoDonacionDTO(
            EstadoDonacion.ENTREGA_FALLIDA,
            "",
            "admin"
        );

    assertThrows(BusinessException.class, () -> service.cambiarEstado(1L, dto));
  }

  // HELPERS

  /**
   * En producción es JPA quien asigna el id al hacer save(). Con el repositorio
   * mockeado hay que simularlo, o el evento de creación falla al desempaquetar
   * un Long nulo en el long primitivo de RegistroDonacionCreadoEvent.
   */
  private void simularPersistenciaDelRegistro() {
    when(registroDonacionRepository.save(any(RegistroDonacion.class))).thenAnswer(invocacion -> {
      RegistroDonacion registro = invocacion.getArgument(0);
      registro.setId(99L);
      return registro;
    });
  }

  private DonacionCreateDTO createDTOHumano() {
    return new DonacionCreateDTO(
        "Descripcion",
        List.of(bienDTO()),
        1L,
        null
    );
  }

  private DonacionCreateDTO createDTOJuridico() {
    return new DonacionCreateDTO(
        "Descripcion",
        List.of(bienDTO()),
        null,
        1L
    );
  }

  private BienCreateDTO bienDTO() {
    return new BienCreateDTO(
        "Arroz",
        1L,
        false,
        null,
        Unidad.UNIDAD,
        2
    );
  }

  private SubCategoria subCategoria() {

    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setId(1L);
    subCategoria.setNombre("Secos");
    subCategoria.setCategoria(categoria);

    return subCategoria;
  }
}