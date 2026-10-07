package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEstadisticasService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Transactional(readOnly = true)
@Service
@RequiredArgsConstructor
public class EstadisticasService implements IEstadisticasService {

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
}