package ar.edu.utn.frba.ddsi.logistica.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.HistorialEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;

public class EntregaTest {

  private Entrega entrega;
  private Camion camion;

  @BeforeEach
  void setUp() {
    entrega = new Entrega();
    camion = new Camion();
    camion.setPatente("ABC123");
  }

  @Test
  @DisplayName("Iniciar traslado cambia estado entrega")
  void iniciarTraslado() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    assertEquals(EstadoEntrega.EN_TRASLADO, entrega.getEstado());
  }

  @Test
  @DisplayName("Iniciar traslado asigna camion")
  void iniciarTrasladoAsignaCamion() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    assertEquals(camion, entrega.getCamionResponsable());
  }

  @Test
  @DisplayName("Iniciar traslado registra su fecha inicio")
  void iniciarTrasladoRegistraInicio() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    assertNotNull(entrega.getFechaInicioTraslado());
  }

  @Test
  @DisplayName("Iniciar traslado registra en su historial")
  void iniciarTrasladoDebeAgregarHistorial() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    assertEquals(2, entrega.getHistorialEstados().size());

    HistorialEstadoEntrega historial = entrega.getHistorialEstados().getLast();

    assertEquals(EstadoEntrega.ASIGNADA, historial.getEstadoAnterior());
    assertEquals(EstadoEntrega.EN_TRASLADO, historial.getEstadoNuevo());
    assertEquals("Chofer", historial.getUsuarioResponsable());
  }

  @Test
  @DisplayName("Confirmar recepción cambia estado entrega")
  void confirmarRecepcionCambiaEstado() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    Foto foto = new Foto();

    entrega.confirmarRecepcion(List.of(foto),"Entidad");

    assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());
  }

  @Test
  @DisplayName("Confirmar recepción debe persistir foto de confirmación")
  void confirmarRecepcionGuardaFotos() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    Foto foto = new Foto();

    entrega.confirmarRecepcion(List.of(foto),"Entidad");

    assertEquals(1, entrega.getFotos().size());
  }

  @Test
  @DisplayName("Confirmar recepción debe registrar fecha entrega")
  void confirmarRecepcionDebeRegistrarFechaEntrega() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    entrega.confirmarRecepcion(List.of(new Foto()),"Entidad");

    assertNotNull(entrega.getFechaEntrega());
  }

  @Test
  @DisplayName("Marca como no recibida cambia estado entrega")
  void marcarNoRecibidaDebeCambiarEstado() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    entrega.marcarNoRecibida("No estaba abierta","Entidad");

    assertEquals(EstadoEntrega.NO_RECIBIDA, entrega.getEstado());
  }

  @Test
  @DisplayName("Volve a pendiente cambia estado entrega")
  void volverAPendienteDebeCambiarEstado() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    entrega.marcarNoRecibida("No estaba","Entidad");

    entrega.volverAPendiente("Volvió al depósito","Admin");

    assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
  }

  @Test
  @DisplayName("Validar transiciones")
  void noDebePermitirTransicionInvalida() {

    assertThrows(IllegalStateException.class, () -> entrega.confirmarRecepcion(List.of(new Foto()),"Entidad"));
  }

  @Test
  @DisplayName("Confirmar recepción entrega pide obligatoriamente foto")
  void confirmarRecepcionFotosObligatorias() {

    entrega.asignarARuta("ruta-1", camion, 1, "Planificador");
    entrega.iniciarTraslado(camion,"Chofer");

    assertThrows(IllegalArgumentException.class, () -> entrega.confirmarRecepcion(null,"Entidad"));
  }

}
