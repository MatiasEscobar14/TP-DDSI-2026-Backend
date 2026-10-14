package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.ISubCategoriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.SubCategoriaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class SubCategoriaServiceTest {

  @Mock
  private ISubCategoriaRepository repository;

  @Mock
  private ICategoriaRepository categoriaRepository;

  @Mock
  private ISubCategoriaMapper mapper;

  @InjectMocks
  private SubCategoriaService service;

  @Test
  @DisplayName("Obtener todas las subcategorías")
  void obtenerTodas() {

    SubCategoria subCategoria = subCategoria();

    when(repository.findAll())
        .thenReturn(List.of(subCategoria));

    when(mapper.toDTO(any(SubCategoria.class)))
        .thenReturn(
            new SubCategoriaDTO(
                1L,
                "Secos",
                1L,
                "Alimentos"
            )
        );

    List<SubCategoriaDTO> resultado =
        service.obtenerTodas();

    assertEquals(1, resultado.size());

    verify(repository).findAll();
  }

  @Test
  @DisplayName("Obtener subcategoría por id")
  void obtenerPorId() {

    SubCategoria subCategoria = subCategoria();

    when(repository.findById(1L))
        .thenReturn(Optional.of(subCategoria));

    when(mapper.toDTO(subCategoria))
        .thenReturn(
            new SubCategoriaDTO(
                1L,
                "Secos",
                1L,
                "Alimentos"
            )
        );

    SubCategoriaDTO dto =
        service.obtenerPorId(1L);

    assertEquals("Secos", dto.nombre());
  }

  @Test
  @DisplayName("Obtener subcategoría inexistente")
  void obtenerPorIdInexistente() {

    when(repository.findById(1L))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId(1L));
  }

  @Test
  @DisplayName("Crear subcategoría correctamente")
  void crearSubCategoria() {

    Categoria categoria = categoria();

    SubCategoriaCreateDTO dto =
        new SubCategoriaCreateDTO(
            "Secos",
            1L
        );

    SubCategoria subCategoria =
        new SubCategoria();

    subCategoria.setNombre("Secos");

    when(repository.existsByNombre("Secos"))
        .thenReturn(false);

    when(categoriaRepository.findById(1L))
        .thenReturn(Optional.of(categoria));

    when(mapper.toSubCategoria(dto))
        .thenReturn(subCategoria);

    when(mapper.toDTO(any(SubCategoria.class)))
        .thenReturn(
            new SubCategoriaDTO(
                1L,
                "Secos",
                1L,
                "Alimentos"
            )
        );

    service.crear(dto);

    ArgumentCaptor<SubCategoria> captor = ArgumentCaptor.forClass(SubCategoria.class);

    verify(repository).save(captor.capture());

    SubCategoria guardada = captor.getValue();

    assertEquals("Secos", guardada.getNombre());
    assertEquals(categoria, guardada.getCategoria());
  }

  @Test
  @DisplayName("Crear subcategoría duplicada")
  void noCrearDuplicada() {

    SubCategoriaCreateDTO dto =
        new SubCategoriaCreateDTO(
            "Secos",
            1L
        );

    when(repository.existsByNombre("Secos"))
        .thenReturn(true);

    assertThrows(BusinessException.class, () -> service.crear(dto));
  }

  @Test
  @DisplayName("Crear con categoría inexistente")
  void noCrearConCategoriaInexistente() {

    SubCategoriaCreateDTO dto =
        new SubCategoriaCreateDTO(
            "Secos",
            1L
        );

    when(repository.existsByNombre("Secos"))
        .thenReturn(false);

    when(categoriaRepository.findById(1L))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.crear(dto));
  }

  @Test
  @DisplayName("Actualizar subcategoría correctamente")
  void actualizarSubCategoria() {

    Categoria categoria = categoria();

    SubCategoria subCategoria =
        subCategoria();

    SubCategoriaUpdateDTO dto =
        new SubCategoriaUpdateDTO(
            "Nueva",
            1L
        );

    when(repository.findById(1L))
        .thenReturn(Optional.of(subCategoria));

    when(repository.findAll())
        .thenReturn(List.of(subCategoria));

    when(categoriaRepository.findById(1L))
        .thenReturn(Optional.of(categoria));

    when(mapper.toDTO(any(SubCategoria.class)))
        .thenReturn(
            new SubCategoriaDTO(
                1L,
                "Nueva",
                1L,
                "Alimentos"
            )
        );

    service.actualizar(1L, dto);

    verify(mapper).updateSubCategoria(dto, subCategoria);
    verify(repository).save(subCategoria);

    assertEquals(categoria, subCategoria.getCategoria());
  }

  @Test
  @DisplayName("Actualizar con nombre duplicado")
  void noActualizarDuplicada() {

    SubCategoria actual =
        subCategoria();

    SubCategoria otra =
        new SubCategoria();

    otra.setId(2L);
    otra.setNombre("Duplicada");

    SubCategoriaUpdateDTO dto =
        new SubCategoriaUpdateDTO(
            "Duplicada",
            1L
        );

    when(repository.findById(1L))
        .thenReturn(Optional.of(actual));

    when(repository.findAll())
        .thenReturn(List.of(actual, otra));

    assertThrows(BusinessException.class, () -> service.actualizar(1L, dto));
  }

  @Test
  @DisplayName("Eliminar subcategoría correctamente")
  void eliminarSubCategoria() {

    SubCategoria subCategoria =
        subCategoria();

    when(repository.findById(1L))
        .thenReturn(Optional.of(subCategoria));

    service.eliminar(1L);

    verify(repository).delete(subCategoria);
  }

  @Test
  @DisplayName("Eliminar subcategoría inexistente")
  void eliminarInexistente() {

    when(repository.findById(1L))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.eliminar(1L));
  }

  // HELPERS

  private Categoria categoria() {

    Categoria categoria = new Categoria();

    categoria.setId(1L);
    categoria.setNombre("Alimentos");

    return categoria;
  }

  private SubCategoria subCategoria() {

    SubCategoria subCategoria =
        new SubCategoria();

    subCategoria.setId(1L);
    subCategoria.setNombre("Secos");
    subCategoria.setCategoria(categoria());

    return subCategoria;
  }
}