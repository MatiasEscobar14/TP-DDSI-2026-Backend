package ar.edu.utn.frba.ddsi.logistica.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.CamionCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.ICamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.impl.CamionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class CamionServiceTest {

  @Mock
  private ICamionRepository repository;

  @Mock
  private ICamionMapper mapper;

  @InjectMocks
  private CamionService service;

  @Test
  void crear() {
    CamionCreateDTO dto = new CamionCreateDTO(
            "CAM-01",
            "AA111VV",
            20.0,
            20.0,
            5000.0
    );

    Camion camion = new Camion();

    CamionDTO salida = new CamionDTO(
            "1", // Podés dejarlo si tu DTO sigue exponiendo un número o ajustarlo si también lo pasaste a String
            "AAA111",
            20.0,
            3.0,
            5000.0,
            true, null, null, null, null
    );

    when(mapper.toEntityFromCreate(dto)).thenReturn(camion);
    when(repository.save(camion)).thenReturn(camion);
    when(mapper.toDTO(camion)).thenReturn(salida);

    CamionDTO resultado = service.crear(dto);

    assertNotNull(resultado);
    assertTrue(camion.getEstaEnDeposito());

    verify(repository).save(camion);
  }

  @Test
  void obtenerPorId() {
    Camion camion = new Camion();
    camion.setId("1"); // Seteamos el ID como String

    CamionDTO dto = new CamionDTO(
            "1",
            "AAA111",
            20.0,
            3.0,
            5000.0,
            true, null, null, null, null
    );

    when(repository.findById("1")).thenReturn(Optional.of(camion)); // Pasamos String
    when(mapper.toDTO(camion)).thenReturn(dto);

    CamionDTO resultado = service.obtenerPorId("1"); // Pasamos String

    assertNotNull(resultado);
  }

  @Test
  void obtenerTodos() {
    Camion camion = new Camion();

    when(repository.findAll()).thenReturn(List.of(camion));
    when(mapper.toDTO(camion)).thenReturn(new CamionDTO(
            "1",
            "AAA111",
            20.0,
            3.0,
            5000.0,
            true, null, null, null, null
    ));

    assertEquals(1, service.obtenerTodos().size());
  }

  @Test
  void eliminarCamion() {
    Camion camion = new Camion();
    camion.setId("1"); // Seteamos el ID como String

    when(repository.findById("1")).thenReturn(Optional.of(camion)); // Pasamos String

    service.eliminar("1"); // Pasamos String

    verify(repository).delete(camion);
  }

  @Test
  void obtenerCamionInexistente() {
    when(repository.findById("99")).thenReturn(Optional.empty()); // Pasamos String

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId("99")); // Pasamos String
  }
}
