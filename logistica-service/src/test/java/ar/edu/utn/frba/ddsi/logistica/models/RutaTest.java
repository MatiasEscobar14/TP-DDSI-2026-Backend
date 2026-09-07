package ar.edu.utn.frba.ddsi.logistica.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;

public class RutaTest {

  private Entrega entrega1;
  private Entrega entrega2;
  private Camion camion;
  private Ruta ruta;

  @BeforeEach
  void setUp() {
    entrega1 = new Entrega();
    entrega2 = new Entrega();
    camion = new Camion();
    ruta = new Ruta(camion);
    camion.setIdCamion(1L);
    camion.setPatente("ABC123");
  }

  @Test
  @DisplayName("Iniciar ruta setea la entidad en curso")
  void iniciarRuta() {

    Camion camion = new Camion();

    Entrega entrega = new Entrega();

    ruta.setCamionAsignado(camion);
    ruta.setEntregas(List.of(entrega));
    ruta.setEnCurso(false);

    ruta.iniciarRuta("Chofer");

    assertTrue(ruta.getEnCurso());
  }

  @Test
  @DisplayName("Iniciar ruta cambia el estado de sus entregas")
  void iniciarRutaCambiaEstadoEntregas() {

    ruta.setCamionAsignado(camion);
    ruta.setEntregas(List.of(entrega1,entrega2));

    ruta.iniciarRuta("Chofer");

    assertEquals(EstadoEntrega.EN_TRASLADO,entrega1.getEstado());
    assertEquals(EstadoEntrega.EN_TRASLADO,entrega2.getEstado());
  }

  @Test

  @DisplayName("Iniciar ruta asigna camion a las entregas")
  void iniciarRutaAsignarCamion() {

    ruta.setCamionAsignado(camion);
    ruta.setEntregas(List.of(entrega1,entrega2));

    ruta.iniciarRuta("Chofer");

    assertEquals(camion,entrega1.getCamionResponsable());
    assertEquals(camion,entrega2.getCamionResponsable());
  }

  @Test
  @DisplayName("Iniciar ruta registra historial en todas las entregas")
  void iniciarRutaRegistraHistorial() {

    ruta.setCamionAsignado(camion);
    ruta.setEntregas(List.of(entrega1, entrega2));

    ruta.iniciarRuta("Chofer");

    assertEquals(1, entrega1.getHistorialEstados().size());
    assertEquals(1, entrega2.getHistorialEstados().size());

    assertEquals(EstadoEntrega.EN_TRASLADO, entrega1.getHistorialEstados().getFirst().getEstadoNuevo());

    assertEquals("Chofer", entrega1.getHistorialEstados().getFirst().getUsuarioResponsable());
  }
}
