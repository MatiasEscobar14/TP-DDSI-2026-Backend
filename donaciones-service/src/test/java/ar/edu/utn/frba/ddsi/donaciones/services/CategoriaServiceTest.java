package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.ICategoriaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.CategoriaService;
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
public class CategoriaServiceTest {

  @Mock
  private ICategoriaRepository repository;

  @Mock
  private ICategoriaMapper mapper;

  @InjectMocks
  private CategoriaService service;

  @Test
  @DisplayName("Obtener todas las categorías")
  void obtenerTodas() {

    Categoria categoria = categoria();

    when(repository.findAll())
        .thenReturn(List.of(categoria));

    when(mapper.toDTO(any(Categoria.class)))
        .thenReturn(new CategoriaDTO(1L, "Alimentos", false, false));

    List<CategoriaDTO> resultado = service.obtenerTodas();

    assertEquals(1, resultado.size());

    verify(repository).findAll();
  }

  @Test
  @DisplayName("Obtener categoría por id")
  void obtenerPorId() {

    Categoria categoria = categoria();

    when(repository.findById(1L))
        .thenReturn(Optional.of(categoria));

    when(mapper.toDTO(categoria))
        .thenReturn(new CategoriaDTO(1L, "Alimentos", false, false));

    CategoriaDTO dto = service.obtenerPorId(1L);

    assertEquals("Alimentos", dto.nombre());
  }

  @Test
  @DisplayName("Obtener categoría inexistente")
  void obtenerCategoriaInexiste() {

    when(repository.findById(1L))
        .thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId(1L)
    );
  }

  @Test
  @DisplayName("Crear categoría correctamente")
  void crearCategoria() {

    CategoriaCreateDTO dto =
        new CategoriaCreateDTO("Alimentos", null, null);

    Categoria categoria = categoria();

    when(repository.existsByNombre("Alimentos"))
        .thenReturn(false);

    when(mapper.toCategoria(dto))
        .thenReturn(categoria);

    when(mapper.toDTO(categoria))
        .thenReturn(new CategoriaDTO(1L, "Alimentos", false, false));

    service.crear(dto);

    ArgumentCaptor<Categoria> captor =
        ArgumentCaptor.forClass(Categoria.class);

    verify(repository).save(captor.capture());

    Categoria guardada = captor.getValue();

    assertEquals("Alimentos", guardada.getNombre());
  }

  @Test
  @DisplayName("Crear categoría con nombre duplicado")
  void noCrearCategoriaDuplicada() {

    CategoriaCreateDTO dto =
        new CategoriaCreateDTO("Alimentos", null, null);

    when(repository.existsByNombre("Alimentos"))
        .thenReturn(true);

    assertThrows(BusinessException.class, () -> service.crear(dto));
  }

  @Test
  @DisplayName("Actualizar categoría correctamente")
  void actualizarCategoria() {

    Categoria categoria = categoria();

    CategoriaUpdateDTO dto =
        new CategoriaUpdateDTO("Nueva", null, null);

    when(repository.findById(1L))
        .thenReturn(Optional.of(categoria));

    when(repository.findAll())
        .thenReturn(List.of(categoria));

    when(mapper.toDTO(any(Categoria.class)))
        .thenReturn(new CategoriaDTO(1L, "Nueva", false, false));

    service.actualizar(1L, dto);

    verify(mapper).updateCategoria(dto, categoria);
    verify(repository).save(categoria);
  }

  @Test
  @DisplayName("Actualizar categoría con nombre duplicado")
  void noActualizarConNombreDuplicado() {

    Categoria categoria = categoria();

    Categoria otra = new Categoria();
    otra.setId(2L);
    otra.setNombre("Duplicada");

    CategoriaUpdateDTO dto =
        new CategoriaUpdateDTO("Duplicada", null, null);

    when(repository.findById(1L))
        .thenReturn(Optional.of(categoria));

    when(repository.findAll())
        .thenReturn(List.of(categoria, otra));

    assertThrows(BusinessException.class, () -> service.actualizar(1L, dto));
  }

  @Test
  @DisplayName("Eliminar categoría correctamente")
  void eliminarCategoria() {

    Categoria categoria = categoria();

    when(repository.findById(1L))
        .thenReturn(Optional.of(categoria));

    service.eliminar(1L);

    verify(repository).delete(categoria);
  }

  @Test
  @DisplayName("Eliminar categoría inexistente")
  void eliminarCategoriaInexistente() {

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
}