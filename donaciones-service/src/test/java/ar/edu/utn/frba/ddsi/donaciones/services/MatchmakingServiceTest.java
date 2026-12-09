package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.procesoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IResultadoMatchmakingRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.MatchmakingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class MatchmakingServiceTest {

  @Mock
  private procesoMatchmaking matchmaking;

  @Mock
  private IDonacionRepository donacionRepository;

  @Mock
  private IEntidadBeneficiariaRepository entidadRepository;

  @Mock
  private IResultadoMatchmakingRepository resultadoMatchmakingRepository;

  @Mock
  private INecesidadRepository necesidadRepository;

  @Mock
  private IDonacionMapper donacionMapper;

  @Mock
  private ApplicationEventPublisher applicationEventPublisher;

  @InjectMocks
  private MatchmakingService service;

  @Test
  @DisplayName("Confirmar asignacion: asigna la entidad, cambia el estado, suma la cantidad y notifica")
  void confirmarAsignacionExito() {
    SubCategoria subCategoria = subCategoria("Sillas");
    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    Donacion donacion = donacionEnDeposito(subCategoria, 20);
    Necesidad necesidad = necesidad(subCategoria, entidad, 30);

    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));
    when(necesidadRepository.findById(2L)).thenReturn(Optional.of(necesidad));
    when(donacionMapper.toDTO(donacion)).thenReturn(mock(DonacionDTO.class));

    service.confirmarAsignacion(1L, 2L, "admin@test.com");

    assertEquals(EstadoDonacion.ASIGNACION_REALIZADA, donacion.getEstado());
    assertEquals(entidad, donacion.getEntidadAsignada());
    assertEquals(1, donacion.getHistorialEstados().size());
    assertEquals("admin@test.com", donacion.getHistorialEstados().get(0).getUsuarioResponsable());

    assertEquals(20, necesidad.getCantidadSatisfecha());
    assertFalse(necesidad.getCompletada());

    verify(donacionRepository).save(donacion);
    verify(necesidadRepository).save(necesidad);
    verify(applicationEventPublisher).publishEvent(any(DonacionAsignadaDomainEvent.class));
  }

  @Test
  @DisplayName("Confirmar asignacion: la cantidad donada completa la necesidad")
  void confirmarAsignacionCompletaLaNecesidad() {
    SubCategoria subCategoria = subCategoria("Sillas");
    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    Donacion donacion = donacionEnDeposito(subCategoria, 30);
    Necesidad necesidad = necesidad(subCategoria, entidad, 30);

    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));
    when(necesidadRepository.findById(2L)).thenReturn(Optional.of(necesidad));
    when(donacionMapper.toDTO(donacion)).thenReturn(mock(DonacionDTO.class));

    service.confirmarAsignacion(1L, 2L, "admin@test.com");

    assertTrue(necesidad.getCompletada());
  }

  @Test
  @DisplayName("Confirmar asignacion: falla si la donacion no existe")
  void confirmarAsignacionDonacionInexistente() {
    when(donacionRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.confirmarAsignacion(1L, 2L, "admin@test.com"));
  }

  @Test
  @DisplayName("Confirmar asignacion: falla si la necesidad no existe")
  void confirmarAsignacionNecesidadInexistente() {
    Donacion donacion = donacionEnDeposito(subCategoria("Sillas"), 20);

    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));
    when(necesidadRepository.findById(2L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.confirmarAsignacion(1L, 2L, "admin@test.com"));
  }

  @Test
  @DisplayName("Confirmar asignacion: falla si la donacion ya no esta en deposito")
  void confirmarAsignacionDonacionNoEnDeposito() {
    SubCategoria subCategoria = subCategoria("Sillas");
    Donacion donacion = donacionEnDeposito(subCategoria, 20);
    donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);

    Necesidad necesidad = necesidad(subCategoria, new EntidadBeneficiaria(), 30);

    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));
    when(necesidadRepository.findById(2L)).thenReturn(Optional.of(necesidad));

    assertThrows(BusinessException.class, () -> service.confirmarAsignacion(1L, 2L, "admin@test.com"));

    verify(donacionRepository, never()).save(any());
  }

  @Test
  @DisplayName("Confirmar asignacion: falla si la necesidad ya fue satisfecha")
  void confirmarAsignacionNecesidadYaCompletada() {
    SubCategoria subCategoria = subCategoria("Sillas");
    Donacion donacion = donacionEnDeposito(subCategoria, 20);

    Necesidad necesidad = necesidad(subCategoria, new EntidadBeneficiaria(), 30);
    necesidad.setCompletada(true);

    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));
    when(necesidadRepository.findById(2L)).thenReturn(Optional.of(necesidad));

    assertThrows(BusinessException.class, () -> service.confirmarAsignacion(1L, 2L, "admin@test.com"));

    verify(donacionRepository, never()).save(any());
  }

  @Test
  @DisplayName("Confirmar asignacion: falla si la subcategoria de la necesidad no coincide con la de la donacion")
  void confirmarAsignacionSubcategoriaNoCoincide() {
    Donacion donacion = donacionEnDeposito(subCategoria("Sillas"), 20);
    Necesidad necesidad = necesidad(subCategoria("Arroz"), new EntidadBeneficiaria(), 30);

    when(donacionRepository.findById(1L)).thenReturn(Optional.of(donacion));
    when(necesidadRepository.findById(2L)).thenReturn(Optional.of(necesidad));

    assertThrows(BusinessException.class, () -> service.confirmarAsignacion(1L, 2L, "admin@test.com"));

    verify(donacionRepository, never()).save(any());
  }

  @Test
  @DisplayName("Resultados de varias donaciones: devuelve el último resultado de cada una y omite las no procesadas")
  void obtenerResultadosParaDonacionesDevuelveElUltimoPorDonacion() {
    ResultadoMatchmaking viejoDe1 = new ResultadoMatchmaking(10L, 1L, List.of());
    ResultadoMatchmaking nuevoDe1 = new ResultadoMatchmaking(15L, 1L, List.of());
    ResultadoMatchmaking unicoDe2 = new ResultadoMatchmaking(12L, 2L, List.of());
    when(resultadoMatchmakingRepository.findByIdDonacionIn(List.of(1L, 2L, 3L)))
            .thenReturn(List.of(nuevoDe1, unicoDe2, viejoDe1));

    List<ResultadoMatchmaking> resultados = service.obtenerResultadosParaDonaciones(List.of(1L, 2L, 3L));

    assertEquals(List.of(nuevoDe1, unicoDe2), resultados);
  }

  @Test
  @DisplayName("Resultados de varias donaciones: sin ids no consulta la base")
  void obtenerResultadosParaDonacionesSinIds() {
    assertTrue(service.obtenerResultadosParaDonaciones(List.of()).isEmpty());
    assertTrue(service.obtenerResultadosParaDonaciones(null).isEmpty());

    verifyNoInteractions(resultadoMatchmakingRepository);
  }

  // HELPERS

  private SubCategoria subCategoria(String nombre) {
    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setNombre(nombre);
    return subCategoria;
  }

  private Donacion donacionEnDeposito(SubCategoria subCategoria, int cantidadBien) {
    Donacion donacion = new Donacion();
    donacion.setSubCategoria(subCategoria);
    donacion.setEstado(EstadoDonacion.EN_DEPOSITO);
    donacion.setBienes(List.of(new Bien("Bien de prueba", null, cantidadBien)));
    return donacion;
  }

  private Necesidad necesidad(SubCategoria subCategoria, EntidadBeneficiaria entidad, int cantidadRequerida) {
    Necesidad necesidad = new Necesidad();
    necesidad.setSubCategoria(subCategoria);
    necesidad.setEntidadBeneficiaria(entidad);
    necesidad.setCantidadRequerida(cantidadRequerida);
    return necesidad;
  }
}
