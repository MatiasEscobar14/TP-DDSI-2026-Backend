package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.BienCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.RecepcionDonacionConfirmada;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoEventoProcesado;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IFileStorageService;
import ar.edu.utn.frba.ddsi.donaciones.validators.EstadoDonacionValidator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
@RequiredArgsConstructor
public class DonacionService implements IDonacionService {

  private static final Logger log =
          LoggerFactory.getLogger(DonacionService.class);

  private final IDonacionRepository donacionRepository;
  private final IDonacionMapper mapper;
  private final IPersonaHumanaRepository humanaRepository;
  private final IPersonaJuridicaRepository juridicaRepository;
  private final IEntidadBeneficiariaRepository entidadRepository;
  private final IRegistroDonacionRepository registroDonacionRepository;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final SeparadorDonacion separadorDonacion;
  private final ApplicationEventPublisher applicationEventPublisher;
  private final IFileStorageService fileStorageService;
  private final IEventoProcesadoRepository eventoProcesadoRepository;
  private final TransactionTemplate transactionTemplate;

  @Override
  public Page<DonacionDTO> obtener(DonacionFiltroDTO filtro, Pageable pageable) {
    return buscarPaginado(filtro, null, null, null, pageable);
  }

  private Page<DonacionDTO> buscarPaginado(DonacionFiltroDTO filtro, Long donanteHumanoId,
                                           Long donanteJuridicoId, Long entidadId, Pageable pageable) {
    DonacionFiltroDTO f = filtro != null
            ? filtro
            : new DonacionFiltroDTO(null, null, null, null, null, null);

    if (f.limite() != null && f.limite() <= 0) {
      throw new BusinessException("El límite debe ser mayor a 0");
    }

    LocalDateTime desdeInicioDelDia = f.desde() != null ? f.desde().atStartOfDay() : null;

    return donacionRepository.buscarPaginado(
                    f.estado(),
                    desdeInicioDelDia,
                    f.categoriaId(),
                    f.subcategoriaId(),
                    f.texto(),
                    donanteHumanoId,
                    donanteJuridicoId,
                    entidadId,
                    pageable)
            .map(mapper::toDTO);
  }
  @Override
  public List<DonacionDTO> obtenerDeEntidad(Long idEntidad, DonacionFiltroDTO filtro) {
    if (!entidadRepository.existsById(idEntidad)) {
      throw new ResourceNotFoundException("No se encontró la entidad beneficiaria con id " + idEntidad);
    }
    return buscar(filtro, null, null, idEntidad);
  }

  @Override
  public List<DonacionDTO> obtenerDePersonaHumana(Long idPersona, DonacionFiltroDTO filtro) {
    if (!humanaRepository.existsById(idPersona)) {
      throw new ResourceNotFoundException("No se encontró la persona humana con id " + idPersona);
    }
    return buscar(filtro, idPersona, null, null);
  }

  @Override
  public List<DonacionDTO> obtenerDePersonaJuridica(Long idPersona, DonacionFiltroDTO filtro) {
    if (!juridicaRepository.existsById(idPersona)) {
      throw new ResourceNotFoundException("No se encontró la persona jurídica con id " + idPersona);
    }
    return buscar(filtro, null, idPersona, null);
  }

  private List<DonacionDTO> buscar(DonacionFiltroDTO filtro, Long donanteHumanoId, Long donanteJuridicoId,
                                   Long entidadId) {
    if (filtro.limite() != null && filtro.limite() <= 0) {
      throw new BusinessException("El límite debe ser mayor a 0");
    }

    LocalDateTime desdeInicioDelDia = filtro.desde() != null ? filtro.desde().atStartOfDay() : null;
    Limit limiteConsulta = filtro.limite() != null ? Limit.of(filtro.limite()) : Limit.unlimited();

    return donacionRepository.buscar(filtro.estado(), desdeInicioDelDia, filtro.categoriaId(),
            filtro.subcategoriaId(), filtro.texto(), donanteHumanoId, donanteJuridicoId, entidadId,
            limiteConsulta)
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public DonacionDTO obtenerPorId(Long id) {
    return mapper.toDTO(getDonacionOrThrow(id));
  }

  @Override
  public RegistroDonacionDTO crear(DonacionCreateDTO dto, List<MultipartFile> fotos, String usuarioResponsable) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    // VALIDACIONES
    validateCreate(dto);
    validateFotos(dto, fotos);

    PersonaHumana humano = validateDonanteHumano(dto.donanteHumanoId());
    PersonaJuridica juridico = validateDonanteJuridico(dto.donanteJuridicoId());

    // ENTIDAD QUE CONTIENE EL REGISTRO TOTAL DE LA DONACION
    RegistroDonacion registroDonacion = new RegistroDonacion(dto.descripcion());
    registroDonacion.setDonanteHumano(humano);
    registroDonacion.setDonanteJuridico(juridico);
    registroDonacion.setFechaCreacion(fechaOperacion);
    registroDonacion.setFechaUltimaModificacion(fechaOperacion);

    //ARMO BIENES CON SUBCATEGORIA
    List<Bien> bienes = dto.bienes()
            .stream()
            .map(b -> {

              Bien bien = mapper.toBien(b);

              var subCategoria = subCategoriaRepository.findById(b.subCategoriaId())
                      .orElseThrow(() -> new ResourceNotFoundException("Subcategoría no encontrada: " + b.subCategoriaId()));

              validateBienSegunCategoria(b, subCategoria);
              bien.setSubCategoria(subCategoria);

              return bien;
            })
            .toList();

    // FOTOS: se guardan recien cuando todos los bienes son validos
    for (int i = 0; i < bienes.size(); i++) {
      Integer indiceFoto = dto.bienes().get(i).indiceFoto();
      if (indiceFoto != null) {
        Bien bien = bienes.get(i);
        bien.setFoto(fileStorageService.guardar(fotos.get(indiceFoto), dto.bienes().get(i).descripcion()));
      }
    }

    registroDonacion.setBienes(bienes);

    List<Donacion> donaciones = separadorDonacion.separar(registroDonacion);

    // ACTUALIZAR INTERACCION
    if (humano != null) {
      humano.setFechaUltimaInteraccion(fechaOperacion);
    } else if (juridico != null) {
      juridico.setFechaUltimaInteraccion(fechaOperacion);
    }

    for (Donacion donacion : donaciones) {

      donacion.setEstado(EstadoDonacion.EN_DEPOSITO);

      registrarHistorialEstado(
              donacion,
              null,
              EstadoDonacion.EN_DEPOSITO,
              null,
              usuarioResponsable,
              fechaOperacion
      );

      donacionRepository.save(donacion);

    }
    registroDonacionRepository.save(registroDonacion);

    UUID eventId = registrarDonacionCreada(registroDonacion);
    applicationEventPublisher.publishEvent(new RecepcionDonacionConfirmada(
        registroDonacion.getId(), donaciones.stream().map(Donacion::getId).toList(),
        bienes.size(), fotos.size(), eventId));

    return mapper.toDTO(registroDonacion);
  }

  @Override
  public DonacionDTO actualizar(Long id, DonacionUpdateDTO dto) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    validateUpdate(id, dto);

    Donacion donacion = getDonacionOrThrow(id);

    mapper.updateDonacion(dto, donacion);

    donacion.setFechaUltimaModificacion(fechaOperacion);

    donacionRepository.save(donacion);
    return mapper.toDTO(donacion);
  }

  @Override
  public void eliminar(Long id) {
    Donacion donacion = getDonacionOrThrow(id);

    if (donacion.getEstado() != EstadoDonacion.EN_DEPOSITO) {
      throw new BusinessException("Solo pueden eliminarse donaciones en depósito");
    }

    donacionRepository.delete(donacion);
  }

  @Override
  public void nuevoEstado(CambioEstadoDonacionEvent event) {

    if (eventoProcesadoRepository.existsByEventId(event.eventId())) {
      log.info("Evento ya procesado. eventId={}", event.eventId());
      return;
    }

    transactionTemplate.executeWithoutResult(status -> {

      Donacion donacion = donacionRepository.findByIdForUpdate(event.donacionId())
              .orElseThrow(() -> new ResourceNotFoundException("Donación inexistente"));
      if (eventoProcesadoRepository.existsByEventId(event.eventId())) return;
      if (donacion.esCambioLogisticoRepetido(event.secuencia())) return;
      donacion.validarSecuenciaLogistica(event.secuencia());

      EstadoDonacion estadoActual = donacion.getEstado();

      EstadoDonacion nuevoEstado = event.estadoDonacion();

      boolean eventoLogisticoTardio = (nuevoEstado == EstadoDonacion.LISTA_PARA_ENTREGAR || nuevoEstado == EstadoDonacion.EN_TRASLADO)
              && (estadoActual == EstadoDonacion.EN_TRASLADO || estadoActual == EstadoDonacion.ENTREGADA || estadoActual == EstadoDonacion.ENTREGA_FALLIDA)
              && donacion.getHistorialEstados().stream().anyMatch(h -> h.getEstadoNuevo() == nuevoEstado);
      boolean historicoYaAplicado = event.secuencia() != null && event.fechaCambio() != null
              && donacion.getFechaUltimaModificacion() != null
              && event.fechaCambio().isBefore(donacion.getFechaUltimaModificacion())
              && donacion.getHistorialEstados().stream().anyMatch(h -> h.getEstadoNuevo() == nuevoEstado);
      if (estadoActual == nuevoEstado || eventoLogisticoTardio || historicoYaAplicado) {
        log.info(
                "La donación {} ya se encuentra en estado {}",
                donacion.getId(),
                nuevoEstado
        );
      } else {

        boolean transicionValida =
                EstadoDonacionValidator.esTransicionValida(
                        estadoActual,
                        nuevoEstado
                );

        if (!transicionValida) {
          throw new BusinessException(
                  "No es posible pasar de " + estadoActual
                          + " a " + nuevoEstado
          );
        }

        LocalDateTime fechaOperacion = event.fechaCambio() != null ? event.fechaCambio() : LocalDateTime.now();

        registrarHistorialEstado(
                donacion,
                estadoActual,
                nuevoEstado,
                null,
                "LOGISTICA_SERVICE",
                fechaOperacion
        );

        donacion.setEstado(nuevoEstado);
        donacion.setFechaUltimaModificacion(fechaOperacion);

        donacionRepository.save(donacion);
      }
      donacion.confirmarSecuenciaLogistica(event.secuencia());
      registrarCambioDeEstado(donacion);

      eventoProcesadoRepository.saveAndFlush(
              new EventoProcesado(
                      event.eventId(),
                      LocalDateTime.now(),
                      TipoEventoProcesado.NUEVO_ESTADO_DONACION
              )
      );

      log.info(
              "Evento procesado correctamente. eventId={}, donacionId={}, estado={}",
              event.eventId(),
              event.donacionId(),
              nuevoEstado
      );
    });
  }

  @Override
  public DonacionDTO cambiarEstado(Long id, CambioEstadoDonacionDTO dto, String usuarioResponsable) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    validateCambioEstado(id,dto);

    Donacion donacion = donacionRepository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Donación inexistente"));

    EstadoDonacion estadoActual = donacion.getEstado();
    EstadoDonacion nuevoEstado = dto.nuevoEstado();

    boolean transicionValida = EstadoDonacionValidator.esTransicionValida(estadoActual, nuevoEstado);

    if(!transicionValida) {
      throw new BusinessException("No es posible pasar de " + estadoActual + " a " + nuevoEstado);
    }

    validarObservaciones(dto);

    registrarHistorialEstado(donacion, estadoActual, nuevoEstado, dto.observacion(), usuarioResponsable, fechaOperacion);

    donacion.setEstado(nuevoEstado);
    donacion.setFechaUltimaModificacion(fechaOperacion);

    donacionRepository.save(donacion);
    registrarCambioDeEstado(donacion);

    return mapper.toDTO(donacion);
  }

  private Donacion getDonacionOrThrow(Long id) {
    return donacionRepository.findById(id)
        .orElseThrow(() ->
            new ResourceNotFoundException("No se encontró donación con id " + id));
  }

  private void validateCreate(DonacionCreateDTO dto) {
    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }

    validateDonante(dto.donanteHumanoId(), dto.donanteJuridicoId());
  }

  // Cada indiceFoto tiene que apuntar a una foto enviada, y todas las fotos tienen que ser imagenes validas
  private void validateFotos(DonacionCreateDTO dto, List<MultipartFile> fotos) {
    for (BienCreateDTO bien : dto.bienes()) {
      Integer indice = bien.indiceFoto();
      if (indice != null && (indice < 0 || indice >= fotos.size())) {
        throw new BusinessException("No se recibió la foto del bien \"" + bien.descripcion() + "\"");
      }
    }
    fotos.forEach(fileStorageService::validar);
  }

  // Datos que exige la categoria: estado (nuevo/usado) y/o fecha de vencimiento
  private void validateBienSegunCategoria(BienCreateDTO bien, SubCategoria subCategoria) {
    Categoria categoria = subCategoria.getCategoria();
    if (categoria == null) {
      return;
    }

    if (categoria.isRequiereEstado() && bien.estaUsado() == null) {
      throw new BusinessException("El bien \"" + bien.descripcion() + "\" debe indicar si es nuevo o usado");
    }

    if (categoria.isPerecedera() && bien.fechaVencimiento() == null) {
      throw new BusinessException("El bien \"" + bien.descripcion() + "\" debe indicar su fecha de vencimiento");
    }

    if (bien.fechaVencimiento() != null && bien.fechaVencimiento().isBefore(LocalDate.now())) {
      throw new BusinessException("BIEN_VENCIDO", "El bien \"" + bien.descripcion() + "\" ya está vencido y no puede donarse");
    }
  }

  private void validateUpdate(Long id, DonacionUpdateDTO dto) {
    if (id == null) {
      throw new BusinessException("El id de la donación es obligatorio");
    }

    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }
  }

  private void validateCambioEstado(Long id, CambioEstadoDonacionDTO dto) {
    if (id == null) {
      throw new BusinessException("El id de la donación es obligatorio");
    }

    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }
  }

  private void validateDonante(Long humanoId, Long juridicoId) {

    boolean tieneHumano = humanoId != null;
    boolean tieneJuridico = juridicoId != null;

    if (!tieneHumano && !tieneJuridico) {
      throw new BusinessException("La donación debe tener un donante");
    }

    if (tieneHumano && tieneJuridico) {
      throw new BusinessException("La donación no puede tener ambos tipos de donante");
    }
  }

  private PersonaJuridica validateDonanteJuridico(Long id) {
    if (id == null) {
      return null;
    }

    return juridicaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Persona jurídica no encontrada"));
  }

  private PersonaHumana validateDonanteHumano(Long id) {

    if (id == null) {
      return null;
    }

    return humanaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Persona humana no encontrada"));
  }

  private void registrarHistorialEstado(Donacion donacion, EstadoDonacion estadoAnterior, EstadoDonacion estadoNuevo, String observacion, String usuarioResponsable, LocalDateTime fechaOperacion) {
    HistorialEstadoDonacion historial = new HistorialEstadoDonacion();

    historial.setEstadoAnterior(estadoAnterior);
    historial.setEstadoNuevo(estadoNuevo);
    historial.setFechaCambio(fechaOperacion);
    historial.setObservacion(observacion);
    historial.setUsuarioResponsable(usuarioResponsable);

    donacion.getHistorialEstados().add(historial);
  }

  private void validarObservaciones(CambioEstadoDonacionDTO dto) {
    if(dto.nuevoEstado() == EstadoDonacion.ENTREGA_FALLIDA) {

      if(dto.observacion() == null || dto.observacion().isBlank()) {
        throw new BusinessException("Debe indicar una observación para entrega fallida");
      }
    }
  }

  private UUID registrarDonacionCreada(RegistroDonacion registroDonacion) {
    CambioEstadoDonacionEvent event =
            new CambioEstadoDonacionEvent(
                    UUID.randomUUID(),
                    registroDonacion.getId(),
                    null,
                    EstadoDonacion.EN_DEPOSITO
            );

    applicationEventPublisher.publishEvent(event);
    return event.eventId();
  }

  private void registrarCambioDeEstado(Donacion donacion){
    CambioEstadoDonacionEvent event =
            new CambioEstadoDonacionEvent(
                    UUID.randomUUID(),
                    null,
                    donacion.getId(),
                    donacion.getEstado()
            );

    applicationEventPublisher.publishEvent(event);
  }

}
