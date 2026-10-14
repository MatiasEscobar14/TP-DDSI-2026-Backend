package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.categoria.CategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

public class CategoriaMapperTest {

  private final ICategoriaMapper mapper = Mappers.getMapper(ICategoriaMapper.class);

  @Test
  @DisplayName("Mapear CategoriaCreateDTO a Categoria")
  void toCategoria() {

    CategoriaCreateDTO dto =
        new CategoriaCreateDTO("Alimentos", null, null);

    Categoria categoria = mapper.toCategoria(dto);

    assertNotNull(categoria);
    assertEquals("Alimentos", categoria.getNombre());
  }

  @Test
  @DisplayName("Mapear Categoria a CategoriaDTO")
  void toDTO() {

    Categoria categoria = new Categoria();
    categoria.setId(1L);
    categoria.setNombre("Ropa");

    CategoriaDTO dto = mapper.toDTO(categoria);

    assertNotNull(dto);
    assertEquals(1L, dto.id());
    assertEquals("Ropa", dto.nombre());
  }

  @Test
  @DisplayName("Actualizar Categoria desde DTO")
  void updateCategoria() {

    Categoria categoria = new Categoria();
    categoria.setId(1L);
    categoria.setNombre("Viejo");

    CategoriaUpdateDTO dto =
        new CategoriaUpdateDTO("Nuevo", null, null);

    mapper.updateCategoria(dto, categoria);

    assertEquals("Nuevo", categoria.getNombre());
    assertEquals(1L, categoria.getId());
  }

  @Test
  @DisplayName("Mapear los requisitos de la categoria al crearla")
  void toCategoriaConRequisitos() {

    Categoria categoria = mapper.toCategoria(new CategoriaCreateDTO("Mobiliario", true, false));

    assertTrue(categoria.isRequiereEstado());
    assertFalse(categoria.isPerecedera());
  }

  @Test
  @DisplayName("Actualizar sin requisitos mantiene los actuales")
  void updateCategoriaSinRequisitosLosMantiene() {

    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");
    categoria.setPerecedera(true);

    mapper.updateCategoria(new CategoriaUpdateDTO("Alimentos secos", null, null), categoria);

    assertTrue(categoria.isPerecedera());
    assertEquals("Alimentos secos", categoria.getNombre());
  }
}
