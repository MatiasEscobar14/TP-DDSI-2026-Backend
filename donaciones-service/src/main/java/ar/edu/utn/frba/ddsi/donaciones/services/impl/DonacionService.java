package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.RegistroDonacionCreadoEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import ar.edu.utn.frba.ddsi.donaciones.validators.EstadoDonacionValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
@RequiredArgsConstructor
public class DonacionService implements IDonacionService {

  private final IDonacionRepository donacionRepository;
  private final IDonacionMapper mapper;
  private final IPersonaHumanaRepository humanaRepository;
  private final IPersonaJuridicaRepository juridicaRepository;
  private final IRegistroDonacionRepository registroDonacionRepository;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final SeparadorDonacion separadorDonacion;
  private final ApplicationEventPublisher applicationEventPublisher;

  @Override
  public List<DonacionDTO> obtener(DonacionFiltroDTO filtro) {
    if (filtro.limite() != null && filtro.limite() <= 0) {
      throw new BusinessException("El límite debe ser mayor a 0");
    }

    LocalDateTime desdeInicioDelDia = filtro.desde() != null ? filtro.desde().atStartOfDay() : null;
    Limit limiteConsulta = filtro.limite() != null ? Limit.of(filtro.limite()) : Limit.unlimited();

    return donacionRepository.buscar(filtro.estado(), desdeInicioDelDia, filtro.categoriaId(),
            filtro.subcategoriaId(), filtro.texto(), limiteConsulta)
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public DonacionDTO obtenerPorId(Long id) {
    return mapper.toDTO(getDonacionOrThrow(id));
  }

  @Override
  public RegistroDonacionDTO crear(DonacionCreateDTO dto) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    // VALIDACIONES
    validateCreate(dto);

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

              bien.setSubCategoria(subCategoria);

              return bien;
            })
            .toList();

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
              "Administrador",
              fechaOperacion
      );

      donacionRepository.save(donacion);

    }
    registroDonacionRepository.save(registroDonacion);

    registrarDonacionCreada(registroDonacion);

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
  public DonacionDTO cambiarEstado(Long id, CambioEstadoDonacionDTO dto) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    validateCambioEstado(id,dto);

    Donacion donacion = getDonacionOrThrow(id);

    EstadoDonacion estadoActual = donacion.getEstado();
    EstadoDonacion nuevoEstado = dto.nuevoEstado();

    boolean transicionValida = EstadoDonacionValidator.esTransicionValida(estadoActual, nuevoEstado);

    if(!transicionValida) {
      throw new BusinessException("No es posible pasar de " + estadoActual + " a " + nuevoEstado);
    }

    validarObservaciones(dto);

    registrarHistorialEstado(donacion, estadoActual, nuevoEstado, dto.observacion(), dto.usuarioResponsable(), fechaOperacion);

    donacion.setEstado(nuevoEstado);
    donacion.setFechaUltimaModificacion(fechaOperacion);

    donacionRepository.save(donacion);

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

  private void registrarDonacionCreada(RegistroDonacion registroDonacion) {
    RegistroDonacionCreadoEvent event =
            new RegistroDonacionCreadoEvent(
                    UUID.randomUUID(),
                    registroDonacion.getId()
            );

    applicationEventPublisher.publishEvent(event);
  }

}