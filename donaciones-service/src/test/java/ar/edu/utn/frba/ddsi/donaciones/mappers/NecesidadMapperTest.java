package ar.edu.utn.frba.ddsi.donaciones.mappers;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class NecesidadMapperTest {
  @Autowired
  private INecesidadMapper mapper;

  @Test
  @DisplayName("Mapear dto a Necesidad")
  void dtoToNecesidad() {

    NecesidadCreateDTO dto =
        new NecesidadCreateDTO(
            1L,
            30,
            "Necesidad",
            TipoNecesidad.RECURRENTE,
            10
        );

    Necesidad necesidad = mapper.toNecesidad(dto);

    assertEquals("Necesidad", necesidad.getDescripcion());

    assertFalse(necesidad.getCompletada());

    assertEquals(0, necesidad.getCantidadSatisfecha());
  }

  @Test
  @DisplayName("Mapear Necesidad a dto")
  void necesidadToDTO() {

    EntidadBeneficiaria entidad = new EntidadBeneficiaria();

    entidad.setId(1L);
    entidad.setRazonSocial("Comedor");

    Necesidad necesidad = new Necesidad();

    necesidad.setId(10L);
    necesidad.setDescripcion("Necesidad");
    necesidad.setTipoNecesidad(TipoNecesidad.RECURRENTE);
    necesidad.setFrecuenciaEnDias(30);
    necesidad.setCantidadRequerida(5);
    necesidad.setCompletada(false);
    necesidad.setEntidadBeneficiaria(entidad);

    SubCategoria sub = new SubCategoria();

    sub.setId(1L);
    sub.setNombre("Ropa");

    necesidad.setSubCategoria(sub);

    NecesidadDTO dto = mapper.toDTO(necesidad);

    assertEquals(entidad.getId(), dto.entidadBeneficiariaId());

    assertEquals(entidad.getRazonSocial(), dto.entidadBeneficiaria());

    assertNotNull(dto.subCategoria());
  }

  @Test
  @DisplayName("Actualizar necesidad ignorando nulls")
  void updateIgnoraNulls() {

    Necesidad necesidad = new Necesidad();

    necesidad.setDescripcion("Original");
    necesidad.setCantidadRequerida(10);

    NecesidadUpdateDTO dto =
        new NecesidadUpdateDTO(
            null,
            null,
            "Nueva descripcion",
            null,
            null,
            null
        );

    mapper.update(dto, necesidad);

    assertEquals("Nueva descripcion", necesidad.getDescripcion());

    assertEquals(10, necesidad.getCantidadRequerida());
  }
}
