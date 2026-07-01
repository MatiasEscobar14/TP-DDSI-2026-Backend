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
import org.springframework.web.multipart.MultipartFile;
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

  //METODO PARA PODER TESTEAR LAS ENTREGAS YA QUE NO ESTA IMPLEMENTADA LA CREACION DE ENTREGAS (PENDIENTE COMPONENTE EXTERNO)
  private Entrega crearEntregaEnTraslado() {

    Donacion donacion = new Donacion();
    donacion.setEstado(EstadoDonacion.EN_TRASLADO);

    Donante donante = new Donante();
    donante.setIdDonante(1L);
    donante.setNombre("Juan Perez");

    donacion.setDonante(donante);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setRazonSocial("Entidad Test");

    donacion.setEntidadDestino(entidad);

    Camion camion = new Camion();
    camion.setIdCamion(1L);

    Entrega entrega = new Entrega();

    entrega.iniciarTraslado(camion,"Chofer");

    entrega.setDonacion(donacion);

    return entrega;
  }

  @Test
  void obtenerTodas() {

    Entrega entrega = new Entrega();

    when(repository.findAll()).thenReturn(List.of(entrega));
    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    assertEquals(1, service.obtenerTodas().size());
  }

  @Test
  void obtenerPorId() {

    Entrega entrega = new Entrega();

    when(repository.findById(1L)).thenReturn(Optional.of(entrega));

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    assertNotNull(service.obtenerPorId(1L));
  }

  @Test
  void confirmarRecepcion() {

    Entrega entrega = crearEntregaEnTraslado();

    MultipartFile archivo = mock(MultipartFile.class);

    Foto foto = new Foto();

    when(repository.findById(1L)).thenReturn(Optional.of(entrega));

    when(fileStorageService.guardarFotos(List.of(archivo)))
        .thenReturn(List.of(foto));

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    service.confirmarRecepcion(1L, List.of(archivo), "Entidad");

    assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());

    assertEquals(EstadoDonacion.ENTREGADA, entrega.getDonacion().getEstado());

    verify(fileStorageService).guardarFotos(List.of(archivo));

    verify(repository).save(entrega);
  }

  @Test
  void marcarNoRecibida() {

    Entrega entrega = crearEntregaEnTraslado();

    NoRecibidaDTO dto = new NoRecibidaDTO("No estaba abierta", "Entidad");

    when(repository.findById(1L)).thenReturn(Optional.of(entrega));

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    service.marcarNoRecibida(1L,dto);

    assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstado());

    assertEquals(EstadoDonacion.ENTREGA_FALLIDA, entrega.getDonacion().getEstado());
  }

  @Test
  void volverAPendiente() {

    Entrega entrega = crearEntregaEnTraslado();

    NoRecibidaDTO dtoNoRecibida = new NoRecibidaDTO("No estaba abierta", "Entidad");

    VolverPendienteDTO dtoVolverPendiente = new VolverPendienteDTO("Volvió", "Admin");

    when(repository.findById(1L)).thenReturn(Optional.of(entrega));

    when(mapper.toDTO(entrega)).thenReturn(mock(EntregaDTO.class));

    service.marcarNoRecibida(1L,dtoNoRecibida);

    service.volverAPendiente(1L,dtoVolverPendiente);

    assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());

    assertEquals(EstadoDonacion.EN_DEPOSITO, entrega.getDonacion().getEstado());
  }

  @Test
  void entregaInexistente() {

    when(repository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId(99L));
  }

  @Test
  void confirmarRecepcionConEstadoInvalido() {

    Entrega entrega = new Entrega();

    MultipartFile archivo = mock(MultipartFile.class);

    when(repository.findById(1L)).thenReturn(Optional.of(entrega));

    assertThrows(BusinessException.class, () -> service.confirmarRecepcion(1L, List.of(archivo),"Entidad"));
  }
}
