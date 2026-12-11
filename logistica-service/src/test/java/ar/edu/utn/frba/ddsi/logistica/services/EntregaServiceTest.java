package ar.edu.utn.frba.ddsi.logistica.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RecepcionDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IEntregaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.impl.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IFileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@ExtendWith(MockitoExtension.class)
public class EntregaServiceTest {

  @Mock
  private IEntregaRepository repository;

  @Mock
  private IEntregaMapper mapper;

  @Mock
  private IFileStorageService fileStorageService;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @InjectMocks
  private EntregaService service;

  // MÉTODO PARA PODER TESTEAR LAS ENTREGAS
  private Entrega crearEntregaEnTraslado() {

    Donacion donacion = new Donacion();
    donacion.setIdDonacion(15L);
    donacion.setEstado(EstadoDonacion.EN_TRASLADO);

    Donante donante = new Donante();
    donante.setIdDonante(1L);
    donante.setNombre("Juan Perez");

    donacion.setDonante(donante);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setRazonSocial("Entidad Test");

    donacion.setEntidadDestino(entidad);

    Camion camion = new Camion();
    camion.setId("1"); // Actualizado a String acorde a Camion

    Entrega entrega = new Entrega();
    entrega.setId("1");

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion, "Chofer");

    entrega.setDonacion(donacion);

    return entrega;
  }

  @Test
  void obtenerTodas() {
    Entrega entrega = new Entrega();
    EntregaDTO entregaDTO = mock(EntregaDTO.class);
    Pageable pageable = PageRequest.of(0, 10);
    Page<Entrega> pageEntregas = new PageImpl<>(List.of(entrega), pageable, 1);

    when(repository.findAll(pageable)).thenReturn(pageEntregas);
    when(mapper.toDTO(entrega)).thenReturn(entregaDTO);

    Page<EntregaDTO> resultado = service.obtenerTodas(pageable);

    assertEquals(1, resultado.getContent().size());
    assertEquals(1, resultado.getTotalElements());
    assertEquals(entregaDTO, resultado.getContent().get(0));
    verify(repository).findAll(pageable);
    verify(mapper).toDTO(entrega);
  }

  @Test
  void obtenerPorId() {

    Entrega entrega = new Entrega();
    entrega.setId("1");

    when(repository.findById("1")).thenReturn(Optional.of(entrega)); // Cambiado a String

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    assertNotNull(service.obtenerPorId("1")); // Cambiado a String
  }

  @Test
  void confirmarRecepcion() {

    Entrega entrega = crearEntregaEnTraslado();

    MultipartFile archivo = mock(MultipartFile.class);

    Foto foto = new Foto();

    when(repository.findById("1")).thenReturn(Optional.of(entrega)); // Cambiado a String

    when(fileStorageService.guardarFotos(List.of(archivo)))
            .thenReturn(List.of(foto));

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    service.confirmarRecepcion("1", List.of(archivo), "Entidad"); // Cambiado a String

    assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());

    assertEquals(EstadoDonacion.ENTREGADA, entrega.getDonacion().getEstado());

    verify(fileStorageService).guardarFotos(List.of(archivo));

    verify(repository).save(entrega);
    verificarCambioPublicado("ENTREGADA", 1);
  }

  @Test
  void marcarNoRecibida() {

    Entrega entrega = crearEntregaEnTraslado();

    NoRecibidaDTO dto = new NoRecibidaDTO("No estaba abierta", "Entidad");

    when(repository.findById("1")).thenReturn(Optional.of(entrega)); // Cambiado a String

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    service.marcarNoRecibida("1", dto); // Cambiado a String

    assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstado());

    assertEquals(EstadoDonacion.ENTREGA_FALLIDA, entrega.getDonacion().getEstado());
    verificarCambioPublicado("ENTREGA_FALLIDA", 1);
  }

  @Test
  void volverAPendiente() {

    Entrega entrega = crearEntregaEnTraslado();

    NoRecibidaDTO dtoNoRecibida = new NoRecibidaDTO("No estaba abierta", "Entidad");

    VolverPendienteDTO dtoVolverPendiente = new VolverPendienteDTO("Volvió", "Admin");

    when(repository.findById("1")).thenReturn(Optional.of(entrega)); // Cambiado a String

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    service.marcarNoRecibida("1", dtoNoRecibida); // Cambiado a String

    service.volverAPendiente("1", dtoVolverPendiente); // Cambiado a String

    assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());

    assertEquals(EstadoDonacion.EN_DEPOSITO, entrega.getDonacion().getEstado());
    verificarCambioPublicado("EN_DEPOSITO", 2);
  }

  @Test
  void entregaInexistente() {

    when(repository.findById("99")).thenReturn(Optional.empty()); // Cambiado a String

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId("99")); // Cambiado a String
  }

  @Test
  void confirmarRecepcionConEstadoInvalido() {

    Entrega entrega = new Entrega();
    entrega.setId("1");

    MultipartFile archivo = mock(MultipartFile.class);

    when(repository.findById("1")).thenReturn(Optional.of(entrega)); // Cambiado a String

    assertThrows(BusinessException.class, () -> service.confirmarRecepcion("1", List.of(archivo), "Entidad")); // Cambiado a String
  }

  @Test
  void obtenerFotoDeLaRecepcion() {

    Foto foto = new Foto();
    foto.setPath("uploads/recepcion.jpg");
    Entrega entrega = new Entrega();
    entrega.setId("1");
    entrega.setFotos(List.of(foto));
    Resource archivo = new ByteArrayResource(new byte[]{1});

    when(repository.findById("1")).thenReturn(Optional.of(entrega));
    when(fileStorageService.cargarFoto(foto)).thenReturn(archivo);

    assertEquals(archivo, service.obtenerFoto("1", 0));
  }

  @Test
  void obtenerFotoConIndiceInexistente() {

    Entrega entrega = new Entrega();
    entrega.setId("1");

    when(repository.findById("1")).thenReturn(Optional.of(entrega));

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerFoto("1", 0));
  }

  private void verificarCambioPublicado(String estadoFinal, int cantidad) {
    var eventos = org.mockito.ArgumentCaptor.forClass(ar.edu.utn.frba.ddsi.logistica.events.dto.CambioEstadoDonacionEvent.class);
    org.mockito.Mockito.verify(eventPublisher, org.mockito.Mockito.times(cantidad)).publishEvent(eventos.capture());
    var ultimo = eventos.getAllValues().getLast();
    assertEquals(estadoFinal, ultimo.estadoDonacion());
    assertEquals(15L, ultimo.donacionId());
    org.junit.jupiter.api.Assertions.assertNull(ultimo.registroDonacionId());
    assertNotNull(ultimo.eventId());
  }

  // Recepciones públicas

  private Entrega entregada(String id, Long idDonacion, LocalDateTime fecha, String... fotos) {
    Donacion donacion = new Donacion();
    donacion.setIdDonacion(idDonacion);
    Entrega entrega = new Entrega();
    entrega.setId(id);
    entrega.setDonacion(donacion);
    entrega.setFechaEntrega(fecha);
    entrega.setFotos(java.util.Arrays.stream(fotos).map(descripcion -> {
      Foto foto = new Foto();
      foto.setPath("uploads/" + descripcion);
      foto.setDescripcion(descripcion);
      return foto;
    }).collect(java.util.stream.Collectors.toList()));
    return entrega;
  }

  @Test
  void recepcionesDevuelveLaUltimaRecepcionDeCadaDonacion() {
    LocalDateTime ayer = LocalDateTime.now().minusDays(1);
    when(repository.findEntregadasByIdDonacionIn(List.of(15L, 16L))).thenReturn(List.of(
            entregada("vieja", 15L, ayer.minusDays(5), "vieja.jpg"),
            entregada("nueva", 15L, ayer, "nueva.jpg", "nueva.png"),
            entregada("otra", 16L, ayer, "otra.png")));

    List<RecepcionDTO> recepciones = service.obtenerRecepciones(List.of(15L, 16L));

    RecepcionDTO de15 = recepciones.stream().filter(r -> r.idDonacion().equals(15L)).findFirst().orElseThrow();
    assertEquals(2, recepciones.size());
    assertEquals(ayer, de15.fechaEntrega());
    assertEquals(List.of("nueva.jpg", "nueva.png"), de15.fotos());
  }

  @Test
  void fotoDeRecepcionSeBuscaEnLaUltimaEntregaConfirmada() {
    Entrega nueva = entregada("nueva", 15L, LocalDateTime.now(), "nueva.jpg");
    Resource foto = new ByteArrayResource(new byte[]{1});
    when(repository.findEntregadasByIdDonacionIn(List.of(15L))).thenReturn(List.of(
            entregada("vieja", 15L, LocalDateTime.now().minusDays(3), "vieja.jpg"), nueva));
    when(repository.findById("nueva")).thenReturn(Optional.of(nueva));
    when(fileStorageService.cargarFoto(nueva.getFotos().get(0))).thenReturn(foto);

    assertEquals(foto, service.obtenerFotoDeRecepcion(15L, 0));
  }

  @Test
  void fotoDeRecepcionFallaSiLaDonacionNoFueRecibida() {
    when(repository.findEntregadasByIdDonacionIn(List.of(99L))).thenReturn(List.of());

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerFotoDeRecepcion(99L, 0));
  }
}
