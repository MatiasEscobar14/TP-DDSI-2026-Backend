package ar.edu.utn.frba.ddsi.logistica.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.RutaCreateDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.List;
public class RutaMapperTest {

  private final IRutaMapper mapper = Mappers.getMapper(IRutaMapper.class);

  @Test
  @DisplayName("Mapear Ruta a RutaDTO")
  void rutaToDTO() {

    Camion camion = new Camion();
    camion.setId("1");
    camion.setPatente("ABC123");

    Ruta ruta = new Ruta(camion);
    ruta.setId("10");
    ruta.setCamionAsignado(camion);
    ruta.setEntregas(List.of());
    ruta.setEnCurso(true);

    RutaDTO dto = mapper.toDTO(ruta);

    assertNotNull(dto);
    assertEquals("10", dto.id());
    assertEquals("ABC123", dto.camionPatente());
    assertTrue(dto.enCurso());
    assertTrue(dto.entregas().isEmpty());
  }

  @Test
  @DisplayName("Mapear RutaCreateDTO a Ruta")
  void toRuta() {
    RutaCreateDTO dto = new RutaCreateDTO(
            1L,
            List.of(2L, 3L)
    );

    Ruta ruta = mapper.toRuta(dto);

    assertNotNull(ruta);
  }
}