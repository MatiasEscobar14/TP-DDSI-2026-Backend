package ar.edu.utn.frba.ddsi.donaciones.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ActividadMensualDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones.ConteoMensual;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.EstadisticasService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class EstadisticasServiceTest {

  @Mock
  private IDonacionRepository donacionRepository;

  @Mock
  private IPersonaHumanaRepository humanaRepository;

  @Mock
  private IPersonaJuridicaRepository juridicaRepository;

  @Mock
  private IEntidadBeneficiariaRepository entidadRepository;

  @InjectMocks
  private EstadisticasService service;

  @Test
  @DisplayName("La actividad mensual cubre los meses pedidos, del más viejo al actual, con 0 en los meses sin datos")
  void actividadMensualCompletaLosMesesVacios() {
    YearMonth actual = YearMonth.now();
    YearMonth haceDosMeses = actual.minusMonths(2);

    when(donacionRepository.contarCreadasPorMes(any()))
        .thenReturn(List.of(conteo(haceDosMeses, 4), conteo(actual, 1)));
    when(donacionRepository.contarPasajesAEstadoPorMes(eq(EstadoDonacion.ENTREGADA), any()))
        .thenReturn(List.of(conteo(haceDosMeses, 2)));

    List<ActividadMensualDTO> actividad = service.obtenerActividadMensual(3);

    assertEquals(List.of(
        new ActividadMensualDTO(haceDosMeses.getYear(), haceDosMeses.getMonthValue(), 4, 2),
        new ActividadMensualDTO(actual.minusMonths(1).getYear(), actual.minusMonths(1).getMonthValue(), 0, 0),
        new ActividadMensualDTO(actual.getYear(), actual.getMonthValue(), 1, 0)
    ), actividad);
  }

  @Test
  @DisplayName("La actividad mensual consulta desde el primer día del mes más viejo")
  void actividadMensualConsultaDesdeElPrimerMes() {
    LocalDateTime desde = YearMonth.now().minusMonths(5).atDay(1).atStartOfDay();

    service.obtenerActividadMensual(6);

    verify(donacionRepository).contarCreadasPorMes(desde);
    verify(donacionRepository).contarPasajesAEstadoPorMes(EstadoDonacion.ENTREGADA, desde);
  }

  @Test
  @DisplayName("La cantidad de meses debe estar entre 1 y 12")
  void actividadMensualValidaLaCantidadDeMeses() {
    assertThrows(BusinessException.class, () -> service.obtenerActividadMensual(0));
    assertThrows(BusinessException.class, () -> service.obtenerActividadMensual(13));
    verifyNoInteractions(donacionRepository);
  }

  private ConteoMensual conteo(YearMonth mes, long cantidad) {
    return new ConteoMensual(mes.getYear(), mes.getMonthValue(), cantidad);
  }
}
