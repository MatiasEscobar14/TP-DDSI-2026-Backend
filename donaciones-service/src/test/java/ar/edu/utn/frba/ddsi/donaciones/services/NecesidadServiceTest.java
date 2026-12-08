package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.INecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.NecesidadService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class NecesidadServiceTest {
  @Mock
  private INecesidadRepository necesidadRepository;

  @Mock
  private IEntidadBeneficiariaRepository entidadRepository;

  @Mock
  private ISubCategoriaRepository subCategoriaRepository;

  @Mock
  private INecesidadMapper mapper;

  @InjectMocks
  private NecesidadService service;

  @Test
  @DisplayName("Crear necesidad correctamente")
  void crearNecesidad() {

    NecesidadCreateDTO dto = createDTO();

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    Necesidad necesidad = new Necesidad();
    SubCategoria subCategoria = new SubCategoria();

    when(entidadRepository.findById(1L)).thenReturn(Optional.of(entidad));

    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.of(subCategoria));

    when(mapper.toNecesidad(dto)).thenReturn(necesidad);

    when(mapper.toDTO(any())).thenReturn(mock(NecesidadDTO.class));

    service.crearNecesidad(1L, dto);

    verify(necesidadRepository).save(necesidad);
    verify(entidadRepository).save(entidad);

    assertEquals(entidad, necesidad.getEntidadBeneficiaria());
    assertEquals(subCategoria, necesidad.getSubCategoria());
  }

  @Test
  @DisplayName("Crear necesidad con entidad inexistente")
  void crearNecesidadEntidadInexistente() {

    when(entidadRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.crearNecesidad(1L, createDTO()));
  }

  @Test
  @DisplayName("Crear necesidad con subcategoria inexistente")
  void crearNecesidadSubcategoriaInexistente() {

    when(entidadRepository.findById(1L)).thenReturn(Optional.of(new EntidadBeneficiaria()));

    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.empty());

    when(mapper.toNecesidad(any())).thenReturn(new Necesidad());

    assertThrows(ResourceNotFoundException.class, () -> service.crearNecesidad(1L, createDTO()));
  }

  @Test
  @DisplayName("Crear necesidad recurrente establece la fecha de inicio del periodo")
  void crearNecesidadRecurrenteEstableceFechaInicioPeriodo() {

    NecesidadCreateDTO dto = createDTO();

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    Necesidad necesidad = new Necesidad();
    necesidad.setTipoNecesidad(TipoNecesidad.RECURRENTE);
    SubCategoria subCategoria = new SubCategoria();

    when(entidadRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.of(subCategoria));
    when(mapper.toNecesidad(dto)).thenReturn(necesidad);
    when(mapper.toDTO(any())).thenReturn(mock(NecesidadDTO.class));

    service.crearNecesidad(1L, dto);

    assertEquals(java.time.LocalDate.now(), necesidad.getFechaInicioPeriodo());
  }

  @Test
  @DisplayName("Reiniciar necesidades recurrentes vencidas resetea solo las que vencieron")
  void reiniciarNecesidadesRecurrentesVencidas() {

    Necesidad vencida = new Necesidad();
    vencida.setTipoNecesidad(TipoNecesidad.RECURRENTE);
    vencida.setFrecuenciaEnDias(7);
    vencida.setFechaInicioPeriodo(java.time.LocalDate.now().minusDays(10));
    vencida.setCantidadRequerida(100);
    vencida.registrarCantidadSatisfecha(100);

    Necesidad vigente = new Necesidad();
    vigente.setTipoNecesidad(TipoNecesidad.RECURRENTE);
    vigente.setFrecuenciaEnDias(7);
    vigente.setFechaInicioPeriodo(java.time.LocalDate.now().minusDays(2));
    vigente.setCantidadRequerida(100);
    vigente.registrarCantidadSatisfecha(50);

    when(necesidadRepository.findAll()).thenReturn(List.of(vencida, vigente));

    assertEquals(1, service.reiniciarNecesidadesRecurrentesVencidas());

    assertEquals(0, vencida.getCantidadSatisfecha());
    assertFalse(vencida.getCompletada());
    assertEquals(50, vigente.getCantidadSatisfecha());

    verify(necesidadRepository).save(vencida);
    verify(necesidadRepository, never()).save(vigente);
  }

  @Test
  @DisplayName("Crear necesidad recurrente sin frecuencia")
  void crearNecesidadRecurrenteSinFrecuencia() {

    NecesidadCreateDTO dto = new NecesidadCreateDTO(
            1L,
            null,
            "Necesidad",
            TipoNecesidad.RECURRENTE,
            10
        );

    assertThrows(BusinessException.class, () -> service.crearNecesidad(1L, dto)
    );
  }

  @Test
  @DisplayName("Obtener necesidad por id")
  void obtenerNecesidadPorId() {

    Necesidad necesidad = new Necesidad();

    when(necesidadRepository.findById(1L)).thenReturn(Optional.of(necesidad));

    when(mapper.toDTO(necesidad)).thenReturn(mock(NecesidadDTO.class));

    assertNotNull(service.obtenerPorId(1L));
  }

  @Test
  @DisplayName("Actualizar necesidad correctamente")
  void actualizarNecesidadCorrectamente() {

    Necesidad necesidad = new Necesidad();
    SubCategoria subCategoria = new SubCategoria();

    when(necesidadRepository.findById(1L)).thenReturn(Optional.of(necesidad));

    when(subCategoriaRepository.findById(1L)).thenReturn(Optional.of(subCategoria));

    when(mapper.toDTO(any())).thenReturn(mock(NecesidadDTO.class));

    NecesidadUpdateDTO dto = updateDTO();

    service.actualizar(1L, dto);

    verify(mapper).update(dto, necesidad);
    verify(necesidadRepository).save(necesidad);
  }

  @Test
  @DisplayName("Actualizar necesidad inexistente")
  void actualizarNecesidadInexistente() {

    when(necesidadRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.actualizar(1L, updateDTO()));
  }

  @Test
  @DisplayName("Eliminar necesidad correctamente")
  void eliminarNecesidadCorrectamente() {

    Necesidad necesidad = new Necesidad();

    when(necesidadRepository.findById(1L)).thenReturn(Optional.of(necesidad));

    service.eliminar(1L);

    verify(necesidadRepository).delete(necesidad);
  }

  @Test
  @DisplayName("Listar necesidades")
  void listarNecesidades() {

    when(necesidadRepository.findAll()).thenReturn(List.of(new Necesidad(),new Necesidad()));

    when(mapper.toDTO(any())).thenReturn(mock(NecesidadDTO.class));

    assertEquals(2, service.obtenerTodas().size()
    );
  }

  // HELPERS

  private NecesidadCreateDTO createDTO() {

    return new NecesidadCreateDTO(
        1L,
        30,
        "Necesidad de prueba",
        TipoNecesidad.RECURRENTE,
        10
    );
  }

  private NecesidadUpdateDTO updateDTO() {

    return new NecesidadUpdateDTO(
        1L,
        15,
        "Actualizada",
        TipoNecesidad.RECURRENTE,
        false,
        20
    );
  }
}
