package ar.edu.utn.frba.ddsi.donaciones.models;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

public class NecesidadTest {

  @Test
  @DisplayName("Registrar cantidad satisfecha por partes no completa la necesidad hasta alcanzar el requerido")
  void registrarCantidadSatisfechaParcial() {
    Necesidad necesidad = necesidadExtraordinaria(30);

    necesidad.registrarCantidadSatisfecha(2);
    necesidad.registrarCantidadSatisfecha(20);

    assertEquals(22, necesidad.getCantidadSatisfecha());
    assertFalse(necesidad.getCompletada());
  }

  @Test
  @DisplayName("Registrar cantidad satisfecha que iguala el requerido completa la necesidad")
  void registrarCantidadSatisfechaCompletaExacto() {
    Necesidad necesidad = necesidadExtraordinaria(30);

    necesidad.registrarCantidadSatisfecha(30);

    assertEquals(30, necesidad.getCantidadSatisfecha());
    assertTrue(necesidad.getCompletada());
  }

  @Test
  @DisplayName("Registrar cantidad satisfecha que supera el requerido tambien completa la necesidad")
  void registrarCantidadSatisfechaCompletaPorExceso() {
    Necesidad necesidad = necesidadExtraordinaria(30);

    necesidad.registrarCantidadSatisfecha(50);

    assertEquals(50, necesidad.getCantidadSatisfecha());
    assertTrue(necesidad.getCompletada());
  }

  @Test
  @DisplayName("Reiniciar periodo resetea cantidad satisfecha, completada y la fecha de inicio")
  void reiniciarPeriodo() {
    Necesidad necesidad = necesidadRecurrente(100, 7, LocalDate.now().minusDays(10));
    necesidad.registrarCantidadSatisfecha(100);

    necesidad.reiniciarPeriodo();

    assertEquals(0, necesidad.getCantidadSatisfecha());
    assertFalse(necesidad.getCompletada());
    assertEquals(LocalDate.now(), necesidad.getFechaInicioPeriodo());
  }

  @Test
  @DisplayName("Una necesidad recurrente cuyo periodo todavia no vencio no se considera vencida")
  void periodoNoVencido() {
    Necesidad necesidad = necesidadRecurrente(100, 7, LocalDate.now().minusDays(3));

    assertFalse(necesidad.periodoVencido());
  }

  @Test
  @DisplayName("Una necesidad recurrente cuyo periodo ya vencio se considera vencida")
  void periodoVencido() {
    Necesidad necesidad = necesidadRecurrente(100, 7, LocalDate.now().minusDays(7));

    assertTrue(necesidad.periodoVencido());
  }

  @Test
  @DisplayName("Una necesidad extraordinaria nunca se considera vencida por periodo")
  void extraordinariaNuncaVencidaPorPeriodo() {
    Necesidad necesidad = necesidadExtraordinaria(30);

    assertFalse(necesidad.periodoVencido());
  }

  private Necesidad necesidadExtraordinaria(int cantidadRequerida) {
    Necesidad necesidad = new Necesidad();
    necesidad.setTipoNecesidad(TipoNecesidad.EXTRAORDINARIA);
    necesidad.setCantidadRequerida(cantidadRequerida);
    return necesidad;
  }

  private Necesidad necesidadRecurrente(int cantidadRequerida, int frecuenciaEnDias, LocalDate fechaInicioPeriodo) {
    Necesidad necesidad = new Necesidad();
    necesidad.setTipoNecesidad(TipoNecesidad.RECURRENTE);
    necesidad.setCantidadRequerida(cantidadRequerida);
    necesidad.setFrecuenciaEnDias(frecuenciaEnDias);
    necesidad.setFechaInicioPeriodo(fechaInicioPeriodo);
    return necesidad;
  }
}