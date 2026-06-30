package ar.edu.utn.frba.ddsi.logistica.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.FotoCreateDTO;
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
    donacion.setEstado(EstadoDonacion.EN_TRASLADO);

    Camion camion = new Camion();
    camion.setIdCamion(5L);

    Foto foto = new Foto();
    foto.setDescripcion("Foto");

    Entrega entrega = new Entrega();
    entrega.setIdEntrega(1L);
    entrega.setDonacion(donacion);
    entrega.setCamionResponsable(camion);
    entrega.setEstado(EstadoEntrega.EN_TRASLADO);
    entrega.setFotos(List.of(foto));

    EntregaDTO dto = mapper.toDTO(entrega);

    assertEquals(1L, dto.idEntrega());
    assertEquals(10L, dto.idDonacion());
    assertEquals(5L, dto.idCamion());
    assertEquals(EstadoEntrega.EN_TRASLADO, dto.estado());
    assertEquals(1, dto.fotos().size());
  }

  @Test
  @DisplayName("Maper FotoCreateDTO a Foto")
  void dtoToFoto() {

    FotoCreateDTO dto = new FotoCreateDTO(
        "/uploads/foto.jpg",
        "Entrega",
        "150KB",
        "jpg"
    );

    Foto foto = mapper.toFoto(dto);

    assertEquals("/uploads/foto.jpg", foto.getPath());
    assertEquals("Entrega", foto.getDescripcion());
    assertEquals("150KB", foto.getTamanio());
    assertEquals("jpg", foto.getExtension());

    assertNotNull(foto.getFechaDeCarga());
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
    camion.setIdCamion(7L);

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
