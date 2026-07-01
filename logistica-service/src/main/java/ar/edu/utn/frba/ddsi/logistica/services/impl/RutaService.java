package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.IniciarRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IRutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IRutaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RutaService implements IRutaService {

  private final IRutaRepository rutaRepository;
  private final IEntregaRepository entregaRepository;
  private final IRutaMapper mapper;

  @Override
  public RutaDTO iniciarRuta(Long id, IniciarRutaDTO dto) {
    validateInicioRuta(dto);

    Ruta ruta = getRutaOrThrow(id);

    if (Boolean.TRUE.equals(ruta.getEnCurso())) {
      throw new BusinessException("La ruta ya fue iniciada");
    }

    ruta.iniciarRuta(dto.usuarioResponsable());

    rutaRepository.save(ruta);

    ruta.getEntregas().forEach(entregaRepository::save);

    return mapper.toDTO(ruta);
  }

  @Override
  public RutaDTO obtenerPorId(Long id) {
    return mapper.toDTO(getRutaOrThrow(id));
  }

  @Override
  public List<RutaDTO> obtenerTodas() {
    return rutaRepository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  private Ruta getRutaOrThrow(Long id) {
    return rutaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe la ruta " + id));
  }

  private void validateInicioRuta(IniciarRutaDTO dto) {
    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }
  }

}
