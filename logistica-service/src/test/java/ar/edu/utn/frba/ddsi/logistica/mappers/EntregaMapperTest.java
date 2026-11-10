package ar.edu.utn.frba.ddsi.logistica.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.FotoDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import java.util.List;

public class EntregaMapperTest {

  private final IEntregaMapper mapper = Mappers.getMapper(IEntregaMapper.class);

  @Test
  @DisplayName("Mapear Entrega a EntregaDTO")
  void EntregaToDTO() {

    Donacion donacion = new Donacion();
    donacion.setIdDonacion(10L);
    donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);

    Camion camion = new Camion();
    camion.setId("camion-5");

    Foto foto = new Foto();
    foto.setDescripcion("Foto");

    Entrega entrega = new Entrega();
    entrega.setId("DON-1");
    entrega.setDonacion(donacion);
    entrega.setCamionResponsable(camion);
    entrega.asignarARuta("ruta", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion, "Chofer");
    entrega.setFotos(List.of(foto));

    EntregaDTO dto = mapper.toDTO(entrega);

    assertEquals("DON-1", dto.idEntrega());
    assertEquals(10L, dto.idDonacion());
    assertEquals("camion-5", dto.idCamion());
    assertEquals("camion-5", dto.historialEstados().getLast().idCamion());
    assertEquals(EstadoEntrega.EN_TRASLADO, dto.estado());
    assertEquals(1, dto.fotos().size());
  }

  @Test
  @DisplayName("Mapear Foto a FotoDTO")
  void FotoToDTO() {

    Foto foto = new Foto();

    foto.setPath("/uploads/test.jpg");
    foto.setDescripcion("desc");
    foto.setExtension("jpg");
    foto.setTamanio("100KB");

    FotoDTO dto = mapper.toFotoDTO(foto);

    assertEquals("/uploads/test.jpg", dto.path());
    assertEquals("desc", dto.descripcion());
    assertEquals("100KB", dto.tamanio());
    assertEquals("jpg", dto.extension());
  }

  @Test
  @DisplayName("Mapear Entrega a DTO, validando historial y fotos")
  void EntregaToEntregaDTO() {

    Donacion donacion = new Donacion();
    donacion.setIdDonacion(1L);

    Camion camion = new Camion();
    camion.setId("7");

    Foto foto = new Foto();
    foto.setPath("/foto.png");

    Entrega entrega = new Entrega();
    entrega.setDonacion(donacion);
    entrega.setCamionResponsable(camion);
    entrega.setFotos(List.of(foto));

    EntregaDTO dto = mapper.toDTO(entrega);

    assertNotNull(dto.fotos());
    assertEquals(1, dto.fotos().size());
  }

}
