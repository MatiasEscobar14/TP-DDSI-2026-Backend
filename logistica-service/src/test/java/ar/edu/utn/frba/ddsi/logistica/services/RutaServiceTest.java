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
  private ICamionRepository camionRepository; // Agregado por si lo usa el servicio

  @Mock
  private IRutaMapper mapper;

  @Mock
  private ApplicationEventPublisher eventPublisher;

  @InjectMocks
  private RutaService service;

  private Ruta ruta;

  @BeforeEach
  void setUp() {
    Camion camion = new Camion();
    camion.setPatente("ABC123");

    Donacion donacion = new Donacion();

    Donante donante = new Donante();
    donante.setNombre("Juan Perez");
    donacion.setDonante(donante);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setRazonSocial("Entidad Test");
    donacion.setEntidadDestino(entidad);

    Entrega entrega = new Entrega();
    entrega.setDonacion(donacion);

    ruta = new Ruta(camion);

    ruta.setId("1"); // Usamos el ID de tipo String de Mongo
    ruta.setCamionAsignado(camion);
    ruta.setEntregas(List.of(entrega));
    ruta.setEnCurso(false);
  }

  @Test
  void iniciarRuta() {
    IniciarRutaDTO input = new IniciarRutaDTO("Chofer");

    RutaDTO output = new RutaDTO(
            "1", // ID en String si tu DTO lo expone así, o ajustalo de acuerdo a tu DTO
            "ABC123",
            List.of(),
            true
    );

    when(repository.findById("1")).thenReturn(Optional.of(ruta)); // Pasamos String
    when(mapper.toDTO(ruta)).thenReturn(output);

    RutaDTO resultado = service.iniciarRuta("1", input); // Pasamos String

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

    when(repository.findById("1")).thenReturn(Optional.of(ruta)); // Pasamos String

    assertThrows(BusinessException.class, () -> service.iniciarRuta("1", input)); // Pasamos String

    verify(repository, never()).save(any());
    verify(entregaRepository, never()).save(any());
    verify(mapper, never()).toDTO(any());
  }

  @Test
  void iniciarRutaPoneEntregasEnTraslado() {
    IniciarRutaDTO input = new IniciarRutaDTO("Chofer");

    when(repository.findById("1")).thenReturn(Optional.of(ruta)); // Pasamos String
    when(mapper.toDTO(any())).thenReturn(mock(RutaDTO.class));

    service.iniciarRuta("1", input); // Pasamos String

    assertEquals(EstadoEntrega.EN_TRASLADO, ruta.getEntregas().getFirst().getEstado());

    verify(repository).save(ruta);
    verify(entregaRepository).save(ruta.getEntregas().getFirst());
  }
}
