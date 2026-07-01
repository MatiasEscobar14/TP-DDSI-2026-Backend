package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.IniciarRutaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.DonanteEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntidadEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.InicioRutaEvent;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IRutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IRutaService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RutaService implements IRutaService {

  private final IRutaRepository rutaRepository;
  private final IEntregaRepository entregaRepository;
  private final IRutaMapper mapper;
  private final ApplicationEventPublisher eventPublisher;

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

    this.eventPublisher.publishEvent(toInicioRutaEvent(ruta));

    return mapper.toDTO(ruta);
  }

  private InicioRutaEvent toInicioRutaEvent(Ruta ruta) {
    List<DonanteEvent> donantes = ruta.getEntregas().stream()
        .map(Entrega::getDonacion)
        .map(Donacion::getDonante)
        .distinct()
        .map(d -> new DonanteEvent(
            d.getNombre(),
            d.getContactos() == null ? List.of() : d.getContactos().stream()
                .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                .toList()
        ))
        .toList();

    List<EntidadEvent> entidades = ruta.getEntregas().stream()
        .map(Entrega::getDonacion)
        .map(Donacion::getEntidadDestino)
        .distinct()
        .map(e -> new EntidadEvent(
            e.getRazonSocial(),
            e.getContacto() == null ? List.of() : e.getContacto().stream()
                .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                .toList()
        ))
        .toList();

    // TODO
    String linkMapa = "";

    return new InicioRutaEvent(donantes, entidades, linkMapa);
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
