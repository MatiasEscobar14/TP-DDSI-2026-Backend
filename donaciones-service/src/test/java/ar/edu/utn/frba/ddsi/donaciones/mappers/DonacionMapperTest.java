package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.BienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

public class DonacionMapperTest {

  private final IDonacionMapper mapper = new IDonacionMapperImpl(Mappers.getMapper(ISubCategoriaMapper.class));

  @Test
  @DisplayName("Mapear nombre de donante humano")
  void mapearNombreDonanteHumano() {

    PersonaHumana humana = new PersonaHumana();
    humana.setNombre("Juan");
    humana.setApellido("Perez");

    Donacion donacion = new Donacion();
    donacion.setDonanteHumano(humana);
    donacion.setEstado(EstadoDonacion.EN_DEPOSITO);

    DonacionDTO dto = mapper.toDTO(donacion);

    assertEquals("Juan Perez", dto.nombreDonante());
  }

  @Test
  @DisplayName("Mapear nombre de donante jurídico")
  void mapearNombreDonanteJuridico() {

    PersonaJuridica juridica = new PersonaJuridica();
    juridica.setRazonSocial("Empresa SRL");

    Donacion donacion = new Donacion();
    donacion.setDonanteJuridico(juridica);

    DonacionDTO dto = mapper.toDTO(donacion);

    assertEquals("Empresa SRL", dto.nombreDonante());
  }

  @Test
  @DisplayName("Mapear bien con categoría y subcategoría")
  void mapearBienConCategoriaYSubcategoria() {

    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setNombre("Secos");
    subCategoria.setCategoria(categoria);

    Bien bien = new Bien();
    bien.setSubCategoria(subCategoria);

    BienDTO dto = mapper.toDTO(bien);

    assertEquals("Secos", dto.subCategoria());
    assertEquals("Alimentos", dto.categoria());
  }

  @Test
  @DisplayName("Mapear subcategoría null")
  void mapearSubcategoriaNull() {

    Bien bien = new Bien();

    BienDTO dto = mapper.toDTO(bien);

    assertNull(dto.subCategoria());
    assertNull(dto.categoria());
  }

  @Test
  @DisplayName("Mapear subcategoría de la donación con su categoría")
  void mapearSubcategoriaDeLaDonacion() {

    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setId(3L);
    subCategoria.setNombre("Arroz");
    subCategoria.setCategoria(categoria);

    Donacion donacion = new Donacion();
    donacion.setSubCategoria(subCategoria);

    DonacionDTO dto = mapper.toDTO(donacion);

    assertEquals(3L, dto.subcategoriaId());
    assertEquals(3L, dto.subCategoria().id());
    assertEquals("Arroz", dto.subCategoria().nombre());
    assertEquals("Alimentos", dto.subCategoria().categoriaNombre());
  }

  @Test
  @DisplayName("Mapear donante null")
  void mapearDonanteNull() {

    Donacion donacion = new Donacion();

    DonacionDTO dto = mapper.toDTO(donacion);

    assertNull(dto.nombreDonante());
  }
}