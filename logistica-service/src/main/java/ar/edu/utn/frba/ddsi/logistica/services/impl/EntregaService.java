package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.ComprobanteEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.DonanteEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntidadEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.logistica.events.dto.EntregaFallidaEvent;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IEntregaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.HistorialEstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IEntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IFileStorageService;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoEntregaValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
@Service
@RequiredArgsConstructor
public class EntregaService implements IEntregaService {

  private final IEntregaRepository repository;
  private final IEntregaMapper mapper;
  private final IFileStorageService fileStorageService;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public List<EntregaDTO> obtenerTodas() {
    return repository.findAll()
            .stream()
            .map(mapper::toDTO)
            .toList();
  }

  @Override
  public EntregaDTO obtenerPorId(String id) {
    return mapper.toDTO(getEntregaOrThrow(id));
  }

  @Override
  public EntregaDTO confirmarRecepcion(String id, List<MultipartFile> fotos, String usuarioResponsable) {

    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.ENTREGADA);

    List<Foto> fotosGuardadas = fileStorageService.guardarFotos(fotos);

    entrega.confirmarRecepcion(fotosGuardadas, usuarioResponsable);

    sincronizarEstadoDonacion(entrega);

    repository.save(entrega);

    this.eventPublisher.publishEvent(toEntregaExitosaEvent(entrega));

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

    sincronizarEstadoDonacion(entrega);

    repository.save(entrega);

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

    sincronizarEstadoDonacion(entrega);

    repository.save(entrega);

    return mapper.toDTO(entrega);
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

  private void sincronizarEstadoDonacion(Entrega entrega) {
    Donacion donacion = entrega.getDonacion();
    if (donacion == null) return;

    switch (entrega.getEstado()) {
      case EN_TRASLADO -> donacion.setEstado(EstadoDonacion.EN_TRASLADO);
      case ENTREGADA -> donacion.setEstado(EstadoDonacion.ENTREGADA);
      case NO_RECIBIDA -> donacion.setEstado(EstadoDonacion.ENTREGA_FALLIDA);
      case PENDIENTE -> donacion.setEstado(EstadoDonacion.EN_DEPOSITO);
    }
  }
}