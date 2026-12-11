package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.RecepcionDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IEntregaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.HistorialEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IEntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IFileStorageService;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoEntregaValidator;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntregaService implements IEntregaService {

  private static final org.slf4j.Logger log = LoggerFactory.getLogger(EntregaService.class);
  private final IEntregaRepository repository;
  private final IEntregaMapper mapper;
  private final IFileStorageService fileStorageService;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public Page<EntregaDTO> obtenerTodas(Pageable pageable) {
    return repository.findAll(pageable)
            .map(mapper::toDTO);
  }
  @Override
  public EntregaDTO obtenerPorId(String id) {
    return mapper.toDTO(getEntregaOrThrow(id));
  }

  @Override
  public Resource obtenerFoto(String id, int indice) {
    List<Foto> fotos = getEntregaOrThrow(id).getFotos();
    if (fotos == null || indice < 0 || indice >= fotos.size()) {
      throw new ResourceNotFoundException("La entrega " + id + " no tiene la foto " + indice);
    }
    return fileStorageService.cargarFoto(fotos.get(indice));
  }

  // Si una donación tuvo varias entregas (p. ej. replanificada), vale la última recepción confirmada
  @Override
  public List<RecepcionDTO> obtenerRecepciones(List<Long> idsDonacion) {
    if (idsDonacion == null || idsDonacion.isEmpty()) {
      return List.of();
    }
    return ultimasRecepciones(idsDonacion).values().stream()
            .map(entrega -> new RecepcionDTO(idDonacion(entrega), entrega.getFechaEntrega(),
                    entrega.getFotos().stream().map(Foto::getDescripcion).toList()))
            .toList();
  }

  @Override
  public Resource obtenerFotoDeRecepcion(Long idDonacion, int indice) {
    Entrega entrega = Optional.ofNullable(ultimasRecepciones(List.of(idDonacion)).get(idDonacion))
            .orElseThrow(() -> new ResourceNotFoundException("La donación " + idDonacion + " no tiene una recepción confirmada"));
    return obtenerFoto(entrega.getId(), indice);
  }

  private Map<Long, Entrega> ultimasRecepciones(List<Long> idsDonacion) {
    BinaryOperator<Entrega> laMasReciente = (a, b) ->
            fechaEntrega(a).isAfter(fechaEntrega(b)) ? a : b;
    return repository.findEntregadasByIdDonacionIn(idsDonacion).stream()
            .filter(entrega -> idDonacion(entrega) != null && entrega.getFotos() != null && !entrega.getFotos().isEmpty())
            .collect(Collectors.toMap(this::idDonacion, entrega -> entrega, laMasReciente));
  }

  private Long idDonacion(Entrega entrega) {
    if (entrega.getIdDonacion() != null) {
      return entrega.getIdDonacion();
    }
    return entrega.getDonacion() != null ? entrega.getDonacion().getIdDonacion() : null;
  }

  private LocalDateTime fechaEntrega(Entrega entrega) {
    return entrega.getFechaEntrega() != null ? entrega.getFechaEntrega() : LocalDateTime.MIN;
  }

  @Override
  public EntregaDTO confirmarRecepcion(String id, List<MultipartFile> fotos, String usuarioResponsable) {

    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.ENTREGADA);

    List<Foto> fotosGuardadas = fileStorageService.guardarFotos(fotos);

    entrega.confirmarRecepcion(fotosGuardadas, usuarioResponsable);

    repository.save(entrega);

    this.eventPublisher.publishEvent(toEntregaExitosaEvent(entrega));

    publicarCambioEstadoDonacion(entrega);

    return mapper.toDTO(entrega);
  }

  private EntregaExitosaEvent toEntregaExitosaEvent(Entrega entrega) {
    Donante d = entrega.getDonacion().getDonante();
    DonanteEvent donanteEvent = new DonanteEvent(
            d.getNombre(),
            d.getContactos() == null ? List.of() : d.getContactos().stream()
                                                   .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                                                   .toList()
    );

    EntidadBeneficiaria e = entrega.getDonacion().getEntidadDestino();
    EntidadEvent entidadEvent = new EntidadEvent(
            e.getRazonSocial(),
            e.getContacto() == null ? List.of() : e.getContacto().stream()
                                                  .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                                                  .toList()
    );

    ComprobanteEntregaDTO comprobante = new ComprobanteEntregaDTO(
            entrega.getFechaEntrega(),
            entrega.getCamionResponsable() == null ? null : new CamionDTO(
                    entrega.getCamionResponsable().getId() != null ? entrega.getCamionResponsable().getId().toString() : null,
                    entrega.getCamionResponsable().getPatente()
            )
    );

    return new EntregaExitosaEvent(donanteEvent, entidadEvent, comprobante);
  }

  @Override
  public EntregaDTO marcarNoRecibida(String id, NoRecibidaDTO dto) {
    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.NO_RECIBIDA);

    entrega.marcarNoRecibida(dto.observacion(), dto.usuarioResponsable());

    repository.save(entrega);
    publicarCambioEstadoDonacion(entrega);

    this.eventPublisher.publishEvent(toEntregaFallidaEvent(entrega));

    return mapper.toDTO(entrega);
  }

  private EntregaFallidaEvent toEntregaFallidaEvent(Entrega entrega) {
    Donante d = entrega.getDonacion().getDonante();
    DonanteEvent donanteEvent = new DonanteEvent(
            d.getNombre(),
            d.getContactos() == null ? List.of() : d.getContactos().stream()
                                                   .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                                                   .toList()
    );

    EntidadBeneficiaria e = entrega.getDonacion().getEntidadDestino();
    EntidadEvent entidadEvent = new EntidadEvent(
            e.getRazonSocial(),
            e.getContacto() == null ? List.of() : e.getContacto().stream()
                                                  .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                                                  .toList()
    );

    String motivo = entrega.getHistorialEstados().stream()
            .filter(h -> h.getEstadoNuevo() == EstadoEntrega.NO_RECIBIDA)
            .map(HistorialEstadoEntrega::getObservacion)
            .reduce((first, second) -> second)
            .orElse(null);

    return new EntregaFallidaEvent(donanteEvent, entidadEvent, motivo);
  }

  @Override
  public EntregaDTO volverAPendiente(String id, VolverPendienteDTO dto) {
    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.PENDIENTE);

    entrega.volverAPendiente(dto.observacion(), dto.usuarioResponsable());

    repository.save(entrega);
    publicarCambioEstadoDonacion(entrega);

    return mapper.toDTO(entrega);
  }

  private void publicarCambioEstadoDonacion(Entrega entrega) {
    CambioEstadoDonacionEvent evento = ar.edu.utn.frba.ddsi.logistica.events.EstadoEntregaEventMapper.desde(
            entrega, entrega.getHistorialEstados().size() - 1);
    eventPublisher.publishEvent(evento);
  }

  private Entrega getEntregaOrThrow(String id) {
    return repository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("No se encontró la entrega con id " + id));
  }

  private void validarTransicion(Entrega entrega, EstadoEntrega nuevo) {
    boolean valido = EstadoEntregaValidator.esTransicionValida(entrega.getEstado(), nuevo);

    if (!valido) {
      throw new BusinessException("Transición inválida: " + entrega.getEstado() + " -> " + nuevo);
    }
  }

}
