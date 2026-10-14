package ar.edu.utn.frba.ddsi.donaciones.persistence;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.HistorialEstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones.ConteoMensual;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * Consultas agrupadas por mes de IDonacionRepository contra H2.
 * Los seeders también cargan donaciones, por eso se compara contra lo que había antes de persistir.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ActividadMensualRepositoryTest {

  private static final YearMonth MES_ANTERIOR = YearMonth.now().minusMonths(1);
  private static final LocalDateTime DESDE = YearMonth.now().minusMonths(5).atDay(1).atStartOfDay();

  @Autowired
  private EntityManager em;

  @Autowired
  private IDonacionRepository repository;

  @Test
  @DisplayName("Cuenta las donaciones creadas por mes, sin incluir las anteriores a la fecha desde")
  void contarCreadasPorMes() {
    long antes = cantidad(repository.contarCreadasPorMes(DESDE), MES_ANTERIOR);
    SubCategoria subCategoria = subCategoriaPersistida();

    em.persist(donacion(subCategoria, MES_ANTERIOR.atDay(3).atTime(10, 0)));
    em.persist(donacion(subCategoria, MES_ANTERIOR.atEndOfMonth().atTime(23, 0)));
    em.persist(donacion(subCategoria, DESDE.minusDays(1)));
    em.flush();

    assertEquals(antes + 2, cantidad(repository.contarCreadasPorMes(DESDE), MES_ANTERIOR));
  }

  @Test
  @DisplayName("Cuenta las entregas en el mes en que la donación pasó a ENTREGADA, no en el de su creación")
  void contarEntregadasPorFechaDeCambio() {
    YearMonth mesActual = YearMonth.now();
    long antesActual = cantidad(entregadas(), mesActual);
    long antesAnterior = cantidad(entregadas(), MES_ANTERIOR);
    SubCategoria subCategoria = subCategoriaPersistida();

    Donacion entregadaEsteMes = donacion(subCategoria, MES_ANTERIOR.atDay(10).atStartOfDay());
    entregadaEsteMes.getHistorialEstados().add(cambio(EstadoDonacion.EN_DEPOSITO, MES_ANTERIOR.atDay(10).atStartOfDay()));
    entregadaEsteMes.getHistorialEstados().add(cambio(EstadoDonacion.ENTREGADA, mesActual.atDay(1).atTime(9, 0)));
    em.persist(entregadaEsteMes);

    Donacion enTraslado = donacion(subCategoria, MES_ANTERIOR.atDay(10).atStartOfDay());
    enTraslado.getHistorialEstados().add(cambio(EstadoDonacion.EN_TRASLADO, MES_ANTERIOR.atDay(12).atStartOfDay()));
    em.persist(enTraslado);
    em.flush();

    assertEquals(antesActual + 1, cantidad(entregadas(), mesActual));
    assertEquals(antesAnterior, cantidad(entregadas(), MES_ANTERIOR));
  }

  private List<ConteoMensual> entregadas() {
    return repository.contarPasajesAEstadoPorMes(EstadoDonacion.ENTREGADA, DESDE);
  }

  private long cantidad(List<ConteoMensual> conteos, YearMonth mes) {
    return conteos.stream()
        .filter(c -> c.anio() == mes.getYear() && c.mes() == mes.getMonthValue())
        .mapToLong(ConteoMensual::cantidad)
        .sum();
  }

  private SubCategoria subCategoriaPersistida() {
    Categoria categoria = new Categoria();
    categoria.setNombre("Alimentos");
    em.persist(categoria);

    SubCategoria subCategoria = new SubCategoria();
    subCategoria.setNombre("Secos");
    subCategoria.setCategoria(categoria);
    em.persist(subCategoria);
    return subCategoria;
  }

  private Donacion donacion(SubCategoria subCategoria, LocalDateTime fechaCreacion) {
    Donacion donacion = new Donacion();
    donacion.setDescripcion("Donación de prueba");
    donacion.setSubCategoria(subCategoria);
    donacion.setEstado(EstadoDonacion.EN_DEPOSITO);
    donacion.setFechaCreacion(fechaCreacion);
    donacion.setFechaUltimaModificacion(fechaCreacion);
    return donacion;
  }

  private HistorialEstadoDonacion cambio(EstadoDonacion nuevo, LocalDateTime fecha) {
    HistorialEstadoDonacion historial = new HistorialEstadoDonacion();
    historial.setEstadoNuevo(nuevo);
    historial.setFechaCambio(fecha);
    return historial;
  }
}
