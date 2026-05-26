package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion.DonacionUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonacionService implements IDonacionService {

  private final IDonacionRepository repository;
  private final IDonacionMapper mapper;
  private final IPersonaHumanaRepository humanaRepository;
  private final IPersonaJuridicaRepository juridicaRepository;

  @Override
  public List<DonacionDTO> obtenerTodas() {
    return repository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public DonacionDTO obtenerPorId(Long id) {
    return mapper.toDTO(getDonacionOrThrow(id));
  }

  @Override
  public DonacionDTO crear(DonacionCreateDTO dto) {
    validateCreate(dto);

    Donacion donacion = mapper.toEntity(dto);

    donacion.setDonanteHumano(validateDonanteHumano(dto.donanteHumanoId()));
    donacion.setDonanteJuridico(validateDonanteJuridico(dto.donanteJuridicoId()));

    donacion.setFechaCreacion(LocalDateTime.now());
    donacion.setFechaUltimaModificacion(LocalDateTime.now());

    repository.save(donacion);

    return mapper.toDTO(donacion);
  }

  @Override
  public DonacionDTO actualizar(Long id, DonacionUpdateDTO dto) {
    validateUpdate(id, dto);
    Donacion donacion = getDonacionOrThrow(id);
    mapper.updateDonacion(dto, donacion);
    donacion.setFechaUltimaModificacion(LocalDateTime.now());
    repository.save(donacion);
    return mapper.toDTO(donacion);
  }

  @Override
  public void eliminar(Long id) {
    Donacion donacion = getDonacionOrThrow(id);
    repository.delete(donacion);
  }

  private Donacion getDonacionOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() ->
            new ResourceNotFoundException("No se encontró donación con id " + id));
  }

  private void validateCreate(DonacionCreateDTO dto) {
    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }

    validateDescripcion(dto.descripcion());
  }

  private void validateUpdate(Long id, DonacionUpdateDTO dto) {

    if (id == null) {
      throw new BusinessException("El id de la donación es obligatorio");
    }

    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }

    validateDescripcion(dto.descripcion());
  }

  private void validateDescripcion(String descripcion) {

    if (descripcion == null || descripcion.isBlank()) {
      throw new BusinessException("La descripción de la donación es obligatoria");
    }
  }

  private PersonaJuridica validateDonanteJuridico(Long id) {
    if (id == null) {
      return null;
    }

    return juridicaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Donante jurídico no encontrado"));
  }

  private PersonaHumana validateDonanteHumano(Long id) {
    if (id == null) {
      return null;
    }

    return humanaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Donante humano no encontrado"));
  }

}