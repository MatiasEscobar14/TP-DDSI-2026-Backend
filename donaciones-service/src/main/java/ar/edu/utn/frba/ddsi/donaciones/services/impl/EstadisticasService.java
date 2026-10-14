package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.ActividadMensualDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones.ConteoMensual;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEstadisticasService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional(readOnly = true)
@Service
@RequiredArgsConstructor
public class EstadisticasService implements IEstadisticasService {

  static final int MAXIMO_MESES = 12;

  private final IDonacionRepository donacionRepository;
  private final IPersonaHumanaRepository humanaRepository;
  private final IPersonaJuridicaRepository juridicaRepository;
  private final IEntidadBeneficiariaRepository entidadRepository;

  @Override
  public EstadisticasDTO obtenerEstadisticas() {
    return new EstadisticasDTO(
        donacionRepository.count(),
        donacionRepository.countByEstado(EstadoDonacion.ENTREGADA),
        donacionRepository.countByFechaCreacionGreaterThanEqual(LocalDate.now().withDayOfMonth(1).atStartOfDay()),
        humanaRepository.count() + juridicaRepository.count(),
        entidadRepository.count()
    );
  }

  @Override
  public List<ActividadMensualDTO> obtenerActividadMensual(int meses) {
    if (meses < 1 || meses > MAXIMO_MESES) {
      throw new BusinessException("La cantidad de meses debe estar entre 1 y " + MAXIMO_MESES);
    }

    YearMonth primerMes = YearMonth.now().minusMonths(meses - 1L);
    LocalDateTime desde = primerMes.atDay(1).atStartOfDay();

    Map<YearMonth, Long> creadas = porMes(donacionRepository.contarCreadasPorMes(desde));
    Map<YearMonth, Long> entregadas =
        porMes(donacionRepository.contarPasajesAEstadoPorMes(EstadoDonacion.ENTREGADA, desde));

    List<ActividadMensualDTO> actividad = new ArrayList<>();
    for (int i = 0; i < meses; i++) {
      YearMonth mes = primerMes.plusMonths(i);
      actividad.add(new ActividadMensualDTO(mes.getYear(), mes.getMonthValue(),
          creadas.getOrDefault(mes, 0L), entregadas.getOrDefault(mes, 0L)));
    }
    return actividad;
  }

  private Map<YearMonth, Long> porMes(List<ConteoMensual> conteos) {
    return conteos.stream()
        .collect(Collectors.toMap(c -> YearMonth.of(c.anio(), c.mes()), ConteoMensual::cantidad));
  }
}
