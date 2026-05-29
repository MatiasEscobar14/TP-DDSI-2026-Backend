package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.INecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.INecesidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NecesidadService implements INecesidadService {

  private final INecesidadRepository repository;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final INecesidadMapper mapper;

  @Override
  public List<NecesidadDTO> obtenerTodas() {
    return repository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public NecesidadDTO obtenerPorId(Long id) {
    return mapper.toDTO(getNecesidadOrThrow(id));
  }

  @Override
  public NecesidadDTO crear(NecesidadCreateDTO dto) {
    validateCreate(dto);

    SubCategoria subCategoria = getSubCategoriaOrThrow(dto.subCategoriaId());

    Necesidad necesidad = mapper.toNecesidad(dto);

    necesidad.setSubCategoria(subCategoria);

    repository.save(necesidad);

    return mapper.toDTO(necesidad);
  }

  @Override
  public NecesidadDTO actualizar(Long id, NecesidadUpdateDTO dto) {
    validateUpdate(id, dto);

    Necesidad necesidad = getNecesidadOrThrow(id);

    mapper.update(dto, necesidad);

    if(dto.subCategoriaId() != null) {
      SubCategoria subCategoria = getSubCategoriaOrThrow(dto.subCategoriaId());
      necesidad.setSubCategoria(subCategoria);
    }

    repository.save(necesidad);

    return mapper.toDTO(necesidad);
  }

  @Override
  public void eliminar(Long id) {
    Necesidad necesidad = getNecesidadOrThrow(id);

    repository.delete(necesidad);
  }

  private Necesidad getNecesidadOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Necesidad no encontrada"));
  }

  private SubCategoria getSubCategoriaOrThrow(Long id) {
    return subCategoriaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Subcategoría no encontrada"));
  }

  private void validateCreate(NecesidadCreateDTO dto) {
    if(dto == null) {
      throw new BusinessException("El body es obligatorio");
    }

    validateTipoNecesidad(dto.tipoNecesidad(), dto.frecuenciaEnDias());
  }

  private void validateUpdate(Long id, NecesidadUpdateDTO dto) {
    if(id == null) {
      throw new BusinessException("El id es obligatorio");
    }

    if(dto == null) {
      throw new BusinessException("El body es obligatorio");
    }

    if(dto.tipoNecesidad() != null || dto.frecuenciaEnDias() != null) {
      TipoNecesidad tipo = dto.tipoNecesidad() != null
              ? dto.tipoNecesidad()
              : getNecesidadOrThrow(id).getTipoNecesidad();

      Integer frecuencia =
          dto.frecuenciaEnDias() != null
              ? dto.frecuenciaEnDias()
              : getNecesidadOrThrow(id).getFrecuenciaEnDias();

      validateTipoNecesidad(tipo, frecuencia);
    }
  }

  private void validateTipoNecesidad(TipoNecesidad tipoNecesidad, Integer frecuenciaEnDias) {
    if(tipoNecesidad == TipoNecesidad.RECURRENTE && frecuenciaEnDias == null) {
      throw new BusinessException("Las necesidades recurrentes deben tener frecuencia en días");
    }
  }
}
