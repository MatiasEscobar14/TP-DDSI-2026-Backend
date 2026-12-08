package ar.edu.utn.frba.ddsi.logistica.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.IniciarRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IRutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.impl.RutaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class RutaServiceTest {

  @Mock
  private IRutaRepository repository;

  @Mock
  private IEntregaRepository entregaRepository;

  @Mock
  private ICamionRepository camionRepository;

  @Mock
  private IRutaMapper mapper;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @Mock
  private tools.jackson.databind.ObjectMapper objectMapper;

  @Mock
  private ar.edu.utn.frba.ddsi.logistica.services.impl.ResultadoPlanificacionService resultadoPlanificacionService;

  @Mock private ar.edu.utn.frba.ddsi.logistica.services.impl.EnlaceSeguimiento enlaceSeguimiento;
  @InjectMocks
  private RutaService service;

  private Ruta ruta;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(enlaceSeguimiento.paraRuta("1")).thenReturn("https://frontend.test/seguimiento?rutaId=1");
    Camion camion = new Camion();
    camion.setPatente("ABC123");
    camion.setId("c1");
    camion.reservar("plan", java.time.LocalDate.now());
    camion.confirmarAsignacion("plan", "1");

    Donacion donacion = new Donacion();
    donacion.setIdDonacion(15L);
    donacion.setEstado(ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion.ASIGNACION_REALIZADA);

    Donante donante = new Donante();
    donante.setNombre("Juan Perez");
    donacion.setDonante(donante);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setRazonSocial("Entidad Test");
    donacion.setEntidadDestino(entidad);

    Entrega entrega = new Entrega();
    entrega.setDonacion(donacion);
    entrega.setId("e1");

    ruta = new Ruta(camion);

    ruta.setId("1"); // El ID de la entidad Ruta sigue siendo String (por MongoDB)
    ruta.setCamionAsignado(camion);
    entrega.asignarARuta("1", camion, 1, "Planificador");
    ruta.setEntregas(List.of(entrega));
    ruta.setEnCurso(false);
    ruta.setEntregaIds(List.of("e1"));
    org.mockito.Mockito.lenient().when(camionRepository.findById("c1")).thenReturn(Optional.of(camion));
    org.mockito.Mockito.lenient().when(entregaRepository.findById("e1")).thenReturn(Optional.of(entrega));
  }

  @Test
  void iniciarRuta() {
    IniciarRutaDTO input = new IniciarRutaDTO("Chofer");

    RutaDTO output = new RutaDTO(
            "1", // Identificador de MongoDB
            "ABC123",
            List.of(),
            true
    );

    when(repository.findById("1")).thenReturn(Optional.of(ruta));
    when(mapper.toDTO(ruta)).thenReturn(output);

    RutaDTO resultado = service.iniciarRuta("1", input);

    assertNotNull(resultado);
    assertTrue(ruta.getEnCurso());

    verify(repository).save(ruta);
    verify(entregaRepository, times(ruta.getEntregas().size())).save(any(Entrega.class));
    verify(mapper).toDTO(ruta);
  }

  @Test
  void iniciarRutaYaIniciada() {
    ruta.setEnCurso(true);

    IniciarRutaDTO input = new IniciarRutaDTO("Chofer");

    when(repository.findById("1")).thenReturn(Optional.of(ruta));

    assertThrows(BusinessException.class, () -> service.iniciarRuta("1", input));

    verify(repository, never()).save(any());
    verify(entregaRepository, never()).save(any());
    verify(mapper, never()).toDTO(any());
  }

  @Test
  void iniciarRutaPoneEntregasEnTraslado() {
    IniciarRutaDTO input = new IniciarRutaDTO("Chofer");

    when(repository.findById("1")).thenReturn(Optional.of(ruta));
    when(mapper.toDTO(any())).thenReturn(mock(RutaDTO.class));

    service.iniciarRuta("1", input);

    assertEquals(EstadoEntrega.EN_TRASLADO, ruta.getEntregas().getFirst().getEstado());
    assertNotNull(ruta.getNotificacionInicio());
    assertEquals("https://frontend.test/seguimiento?rutaId=1", ruta.getNotificacionInicio().getLinkMapa());
    assertEquals("inicio:1", ruta.getNotificacionInicio().getEventId());
    assertNotNull(ruta.getFechaInicio());
    verify(eventPublisher, never()).publishEvent(any());

    verify(repository).save(ruta);
    verify(entregaRepository).save(ruta.getEntregas().getFirst());
  }

  @Test
  void consultarRutaMuestraLaRecepcionActualEnLugarDeLaCopiaAnterior() {
    Entrega actual = ruta.getEntregas().getFirst();
    actual.iniciarTraslado(ruta.getCamionAsignado(), "Chofer");
    actual.confirmarRecepcion(List.of(new ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto()), "Entidad");
    Entrega copiaAnterior = new Entrega();
    copiaAnterior.setId("e1");
    ruta.setEntregas(List.of(copiaAnterior));
    when(repository.findById("1")).thenReturn(Optional.of(ruta));
    when(mapper.toDTO(ruta)).thenReturn(mock(RutaDTO.class));

    service.obtenerPorId("1");

    assertEquals(EstadoEntrega.ENTREGADA, ruta.getEntregas().getFirst().getEstado());
    org.junit.jupiter.api.Assertions.assertSame(actual, ruta.getEntregas().getFirst());
    verify(repository, never()).save(any());
    verify(mapper).toDTO(ruta);
  }

  @Test
  void listarRutasCargaLasEntregasEnElOrdenDeLosIds() {
    Entrega segunda = new Entrega();
    segunda.setId("e2");
    ruta.setEntregaIds(List.of("e2", "e1"));
    when(entregaRepository.findById("e2")).thenReturn(Optional.of(segunda));
    when(repository.findAll()).thenReturn(List.of(ruta));
    when(mapper.toDTO(ruta)).thenReturn(mock(RutaDTO.class));

    service.obtenerTodas();

    assertEquals(List.of("e2", "e1"), ruta.getEntregas().stream().map(Entrega::getId).toList());
    verify(repository, never()).save(any());
  }

  @Test
  void callbackDesconocidoNoCreaRutasVacias() {
    String body = "callback";
    var evento = new ar.edu.utn.frba.ddsi.logistica.dtos.input.RespuestaRutaDTO(
            "evento", "routing.completed", "desconocida", null,
            new ar.edu.utn.frba.ddsi.logistica.dtos.input.PlanningResultDto(List.of(mock(ar.edu.utn.frba.ddsi.logistica.dtos.input.RouteResultDto.class)), List.of()), null);
    when(objectMapper.readValue(body, ar.edu.utn.frba.ddsi.logistica.dtos.input.RespuestaRutaDTO.class)).thenReturn(evento);
    when(resultadoPlanificacionService.procesar(evento)).thenReturn(false);

    assertThrows(ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException.class, () -> service.procesarEventoAsincrono(body));

    verify(repository, never()).save(any());
    org.mockito.Mockito.verifyNoInteractions(camionRepository, entregaRepository);
  }

  @Test
  void firmaValidaConservaLosEspaciosDelBodyOriginal() throws Exception {
    String secreto = "secreto-de-prueba";
    org.springframework.test.util.ReflectionTestUtils.setField(service, "secret", secreto);
    String body = " \n{\"request_id\":\"plan-1\"}\n ";
    javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
    mac.init(new javax.crypto.spec.SecretKeySpec(secreto.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
    String firma = "sha256=" + java.util.HexFormat.of().formatHex(mac.doFinal(body.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

    assertTrue(service.esFirmaValida(body, firma));
    org.junit.jupiter.api.Assertions.assertFalse(service.esFirmaValida(body.trim(), firma));
  }
}
