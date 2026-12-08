package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.*;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.*;
import java.util.*;
import static ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion.*;

@Component
@RequiredArgsConstructor
public class DonacionSeeder {
  private final IDonacionRepository repository;
  private final IRegistroDonacionRepository registros;
  private final IMedidasLogisticasRepository medidas;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final IPersonaHumanaRepository personas;
  private final IEntidadBeneficiariaRepository entidades;

  // Mismo anclaje de fechas en los tres seeders. Ejecutar la primera carga sobre bases vacías.
  static LocalDateTime hoy() {
    return LocalDate.now(ZoneId.of("America/Argentina/Buenos_Aires")).atStartOfDay();
  }

  public void seed() {
    if (repository.count() != 0) return;
    var hoy = hoy();
    var mes = hoy.withDayOfMonth(1);
    crear(1L, "F4-01", 16L, null, "Lentejas", 20, EN_DEPOSITO, hoy.minusDays(1));
    crear(2L, "F6-01", 19L, 30L, "Arroz", 10, EN_TRASLADO, hoy.minusDays(1));
    crear(3L, "ERROR3-01", 23L, 35L, "Arroz", 10, EN_TRASLADO, hoy.minusDays(1));
    crear(4L, "RESILIENCIA-01", 24L, 36L, "Arroz", 10, EN_TRASLADO, hoy.minusDays(1));
    crear(5L, "F7-PARCIAL", 20L, 31L, "Sillas", 6, ENTREGADA, hoy.minusDays(2));
    crear(6L, "F7-COMPLETA", 20L, 31L, "Mesas", 1, ENTREGADA, hoy.minusDays(3));
    crear(7L, "F7-RECURRENTE", 20L, 31L, "Fideos", 100, ENTREGADA, hoy.minusDays(8));
    crear(8L, "F8-JUAN-HABIL", 2L, 32L, "Arroz", 11, ENTREGADA, mes.minusMonths(2).plusDays(1));
    crear(9L, "F8-JUAN-ALIMENTOS", 2L, 32L, "Arroz", 1, ENTREGADA, mes.minusMonths(1).plusDays(1));
    crear(10L, "F8-JUAN-ROPA", 2L, 33L, "Camisa", 1, ENTREGADA, mes.minusMonths(1).plusDays(2));
    crear(11L, "F8-JUAN-RACHA", 2L, 32L, "Arroz", 1, ENTREGADA, mes.minusMonths(1).plusDays(4));
    crear(12L, "F8-CARLOS-HABIL", 3L, 32L, "Arroz", 11, ENTREGADA, mes.minusMonths(4).plusDays(1));
    crear(13L, "F8-CARLOS-ALIMENTOS", 3L, 32L, "Arroz", 1, ENTREGADA, mes.minusMonths(4).plusDays(2));
    crear(14L, "F8-CARLOS-ROPA", 3L, 33L, "Camisa", 1, ENTREGADA, mes.minusMonths(4).plusDays(3));
    crear(15L, "F8-CARLOS-RACHA-1", 3L, 32L, "Arroz", 1, ENTREGADA, mes.minusMonths(4).plusDays(5));
    crear(16L, "F8-CARLOS-RACHA-2", 3L, 33L, "Arroz", 1, ENTREGADA, mes.minusMonths(3).plusDays(5));
    crear(17L, "F8-CARLOS-PARCIAL", 3L, 32L, "Arroz", 5, ENTREGADA, hoy);
  }

  // Una donación, un registro y un bien por fila. Los IDs reales se verifican al persistir.
  // No se fuerzan IDs JPA ni se inventan referencias en las bases consumidoras.
  Donacion crear(long esperado, String descripcion, long usuarioDonante, Long usuarioEntidad,
                 String subNombre, int cantidad, EstadoDonacion estado, LocalDateTime fecha) {
    var p = personas.findByUsuarioId(usuarioDonante).stream().findFirst().orElseThrow();
    var sub = subCategoriaRepository.findByNombre(subNombre).orElseThrow();
    var d = new Donacion();
    d.setDescripcion(descripcion);
    d.setDonanteHumano(p);
    d.setSubCategoria(sub);
    if (usuarioEntidad != null) {
      d.setEntidadAsignada(entidades.findByUsuarioId(usuarioEntidad).stream().findFirst().orElseThrow());
    }
    d.setFechaCreacion(fecha);
    d.setEstado(estado);
    var pasos = new ArrayList<>(List.of(EN_DEPOSITO));
    if (usuarioEntidad != null) pasos.add(ASIGNACION_REALIZADA);
    if (estado == EN_TRASLADO || estado == ENTREGADA) {
      pasos.add(LISTA_PARA_ENTREGAR);
      pasos.add(EN_TRASLADO);
    }
    if (estado == ENTREGADA) pasos.add(ENTREGADA);
    for (int i = 0; i < pasos.size(); i++) {
      d.getHistorialEstados().add(new HistorialEstadoDonacion(
          i == 0 ? null : pasos.get(i-1), pasos.get(i), fecha.plusSeconds(i * 30L),
          "Precondición " + descripcion, "Seeder"));
    }
    d.setFechaUltimaModificacion(fecha.plusSeconds((pasos.size() - 1) * 30L));
    d.setUltimaSecuenciaLogistica(estado == ENTREGADA ? 3L : estado == EN_TRASLADO ? 2L : 0L);
    var bien = new Bien(subNombre + " - " + descripcion, Unidad.UNIDAD, cantidad);
    bien.setSubCategoria(sub);
    bien.setDonacion(d);
    if (sub.getCategoria().isRequiereEstado()) bien.setEstaUsado(false);
    if (sub.getCategoria().isPerecedera()) bien.setFechaVencimiento(hoy().toLocalDate().plusYears(1));
    d.setBienes(new ArrayList<>(List.of(bien)));
    d = repository.saveAndFlush(d);
    var registro = new RegistroDonacion(descripcion);
    registro.setDonanteHumano(p);
    registro.setEntidadBeneficiaria(d.getEntidadAsignada());
    registro.setFechaCreacion(fecha);
    registro.setFechaUltimaModificacion(d.getFechaUltimaModificacion());
    registro.getDonaciones().add(d);
    registro = registros.saveAndFlush(registro);
    verificar(esperado, d.getId(), "donación");
    verificar(esperado, registro.getId(), "registro");
    verificar(esperado, d.getBienes().getFirst().getId(), "bien");
    if (usuarioEntidad != null) {
      var medida = medidas.save(new MedidasLogisticas(d.getId(), (double) cantidad,
          descripcion.startsWith("Flujo 5 -") ? 2.0 : 1.0));
      if (estado == ASIGNACION_REALIZADA && !ElegibilidadPlanificacion.esElegible(d, medida, registro.getId()))
        throw new IllegalStateException("Donación no elegible: " + descripcion);
    }
    return d;
  }

  private void verificar(long esperado, Long real, String tipo) {
    if (!Long.valueOf(esperado).equals(real))
      throw new IllegalStateException("Seeder: ID " + tipo + " esperado " + esperado + ", real " + real
          + ". Reinicializar las bases de demostración juntas.");
  }
}
