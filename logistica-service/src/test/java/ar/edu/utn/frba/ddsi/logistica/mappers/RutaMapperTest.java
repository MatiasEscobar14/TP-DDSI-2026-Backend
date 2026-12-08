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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import java.util.List;
@SpringJUnitConfig(classes = {IRutaMapperImpl.class, IEntregaMapperImpl.class})
public class RutaMapperTest {

  @Autowired
  private IRutaMapper mapper;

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
    assertEquals("1", dto.camionId());
    assertEquals("EN_CURSO", dto.estado());
    assertEquals(ruta.getFechaPlanificacion(), dto.fechaPlanificacion());
    var json = new tools.jackson.databind.ObjectMapper().readTree(new tools.jackson.databind.ObjectMapper().writeValueAsString(dto));
    assertEquals("ABC123", json.path("truckId").asText());
  }

  @Test
  @DisplayName("Mapear RutaCreateDTO a Ruta")
  void toRuta() {
    RutaCreateDTO dto = new RutaCreateDTO(
            "camion-1",
            List.of("DON-2", "DON-3")
    );

    Ruta ruta = mapper.toRuta(dto);

    assertNotNull(ruta);
    assertEquals(List.of("DON-2", "DON-3"), ruta.getEntregaIds());
  }

  @Test
  void rutaUsaElMismoMapeoDeEntregaEHistorial() {
    Camion camion = new Camion();
    camion.setId("camion-abc");
    Donacion donacion = new Donacion();
    donacion.setIdDonacion(99L);
    donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
    Entrega entrega = new Entrega();
    entrega.setId("DON-99");
    entrega.setDonacion(donacion);
    entrega.asignarARuta("ruta", camion, 1, "Planificador");
    Ruta ruta = new Ruta(camion);
    ruta.setEntregas(List.of(entrega));
    var entidad = new ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria();
    entidad.setIdEntidad(7L); entidad.setRazonSocial("Comedor");
    var ubicacion = new ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Ubicacion();
    ubicacion.setDireccion("Calle 123"); ubicacion.setLatitud("-34.6"); ubicacion.setLongitud("-58.4");
    entidad.setUbicacion(ubicacion); donacion.setEntidadDestino(entidad);
    var parada = mapper.toDTO(ruta).paradas().getFirst();
    assertEquals(1, parada.orden()); assertEquals(99L, parada.idDonacion());
    assertEquals(7L, parada.entidadBeneficiariaId()); assertEquals("Calle 123", parada.direccion());
    assertEquals("-34.6", parada.latitud());
    var dto = mapper.toDTO(ruta).entregas().getFirst();
    assertEquals("DON-99", dto.idEntrega());
    assertEquals("camion-abc", dto.idCamion());
    assertEquals(99L, dto.idDonacion());
    assertEquals("camion-abc", dto.historialEstados().getFirst().idCamion());
  }
}
