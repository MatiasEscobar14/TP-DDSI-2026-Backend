package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.NoRecibidaDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.VolverPendienteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IEntregaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IEntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IFileStorageService;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoEntregaValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntregaService implements IEntregaService {

  private final IEntregaRepository repository;
  private final IEntregaMapper mapper;
  private final IFileStorageService fileStorageService;

  @Override
  public List<EntregaDTO> obtenerTodas() {
    return repository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public EntregaDTO obtenerPorId(Long id) {
    return mapper.toDTO(getEntregaOrThrow(id));
  }

  @Override
  public EntregaDTO confirmarRecepcion(Long id, List<MultipartFile> fotos, String usuarioResponsable) {

    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.ENTREGADA);

    List<Foto> fotosGuardadas = fileStorageService.guardarFotos(fotos);

    entrega.confirmarRecepcion(fotosGuardadas, usuarioResponsable);

    sincronizarEstadoDonacion(entrega);

    repository.save(entrega);

    return mapper.toDTO(entrega);
  }

  @Override
  public EntregaDTO marcarNoRecibida(Long id, NoRecibidaDTO dto) {
    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.NO_RECIBIDA);

    entrega.marcarNoRecibida(dto.observacion(), dto.usuarioResponsable());

    sincronizarEstadoDonacion(entrega);

    repository.save(entrega);

    return mapper.toDTO(entrega);
  }

  @Override
  public EntregaDTO volverAPendiente(Long id, VolverPendienteDTO dto) {
    Entrega entrega = getEntregaOrThrow(id);

    validarTransicion(entrega, EstadoEntrega.PENDIENTE);

    entrega.volverAPendiente(dto.observacion(), dto.usuarioResponsable());

    sincronizarEstadoDonacion(entrega);

    repository.save(entrega);

    return mapper.toDTO(entrega);
  }

  private Entrega getEntregaOrThrow(Long id) {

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

  //SINCRONIZA EL ESTADO DE LA DONACION, LOCALMENTE A NIVEL SERVICIO
  private void sincronizarEstadoDonacion(Entrega entrega) {

    Donacion donacion = entrega.getDonacion();

    switch (entrega.getEstado()) {

      case EN_TRASLADO ->
          donacion.setEstado(EstadoDonacion.EN_TRASLADO);

      case ENTREGADA ->
          donacion.setEstado(EstadoDonacion.ENTREGADA);

      case NO_RECIBIDA ->
          donacion.setEstado(EstadoDonacion.ENTREGA_FALLIDA);

      case PENDIENTE ->
          donacion.setEstado(EstadoDonacion.EN_DEPOSITO);
    }
  }
}


