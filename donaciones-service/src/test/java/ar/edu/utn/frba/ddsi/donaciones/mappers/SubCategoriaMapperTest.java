package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.subcategoria.SubCategoriaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

public class SubCategoriaMapperTest {

  private final ISubCategoriaMapper mapper = Mappers.getMapper(ISubCategoriaMapper.class);

  @Test
  @DisplayName("Mapear SubCategoriaCreateDTO a SubCategoria")
  void toSubCategoria() {

    SubCategoriaCreateDTO dto =
        new SubCategoriaCreateDTO(
            "Secos",
            1L
        );

    SubCategoria subCategoria =
        mapper.toSubCategoria(dto);

    assertNotNull(subCategoria);
    assertEquals("Secos", subCategoria.getNombre());
  }

  @Test
  @DisplayName("Mapear SubCategoria a DTO")
  void toDTO() {

    Categoria categoria = new Categoria();
    categoria.setId(1L);
    categoria.setNombre("Alimentos");

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setId(1L);
    subCategoria.setNombre("Secos");
    subCategoria.setCategoria(categoria);

    SubCategoriaDTO dto =
        mapper.toDTO(subCategoria);

    assertNotNull(dto);

    assertEquals(1L, dto.id());
    assertEquals("Secos", dto.nombre());
    assertEquals("Alimentos", dto.categoriaNombre());
  }

  @Test
  @DisplayName("Actualizar SubCategoria desde DTO")
  void updateSubCategoria() {

    Categoria categoria = new Categoria();
    categoria.setId(1L);
    categoria.setNombre("Vieja");

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setId(1L);
    subCategoria.setNombre("Anterior");
    subCategoria.setCategoria(categoria);

    SubCategoriaUpdateDTO dto =
        new SubCategoriaUpdateDTO(
            "Nueva",
            2L
        );

    mapper.updateSubCategoria(dto, subCategoria);

    assertEquals("Nueva", subCategoria.getNombre());

    // El mapper NO actualiza la categoría
    assertEquals(categoria, subCategoria.getCategoria());
  }
}