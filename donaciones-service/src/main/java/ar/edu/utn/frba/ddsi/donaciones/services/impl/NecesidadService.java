package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.INecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ISubCategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.INecesidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Transactional
@Service
@RequiredArgsConstructor
public class NecesidadService implements INecesidadService {

  private final INecesidadRepository necesidadRepository;
  private final IEntidadBeneficiariaRepository entidadRepository;
  private final ISubCategoriaRepository subCategoriaRepository;
  private final INecesidadMapper mapper;

  //NECESIDADES

  @Override
  public NecesidadDTO crearNecesidad(Long entidadId, NecesidadCreateDTO dto) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    validateNecesidadCreate(entidadId, dto);

    EntidadBeneficiaria entidad = getEntidadOrThrow(entidadId);

    Necesidad necesidad = mapper.toNecesidad(dto);

    necesidad.setEntidadBeneficiaria(entidad);

    SubCategoria subCategoria = subCategoriaRepository.findById(dto.subCategoriaId())
        .orElseThrow(() -> new ResourceNotFoundException("Subcategoría no encontrada"));

    necesidad.setSubCategoria(subCategoria);

    if (necesidad.getTipoNecesidad() == TipoNecesidad.RECURRENTE) {
      necesidad.setFechaInicioPeriodo(LocalDate.now());
    }

    necesidadRepository.save(necesidad);

    entidad.addNecesidad(necesidad);

    entidad.setFechaUltimaModificacion(fechaOperacion);

    entidadRepository.save(entidad);

    return mapper.toDTO(necesidad);
  }

  @Override
  public List<NecesidadDTO> obtenerTodas() {
    return necesidadRepository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public NecesidadDTO obtenerPorId(Long id) {
    return mapper.toDTO(getNecesidadOrThrow(id));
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

    necesidadRepository.save(necesidad);

    return mapper.toDTO(necesidad);
  }

  @Override
  public void eliminar(Long id) {
    Necesidad necesidad = getNecesidadOrThrow(id);

    necesidadRepository.delete(necesidad);
  }

  //NECESIDADES DE UNA ENTIDAD

  @Override
  public List<NecesidadDTO> obtenerPorEntidad(Long idEntidad) {

    EntidadBeneficiaria entidad = getEntidadOrThrow(idEntidad);

    return entidad.getNecesidades().stream().map(mapper::toDTO).toList();
  }

  @Override
  public NecesidadDTO obtenerPorEntidadYId(Long idEntidad, Long idNecesidad) {

    EntidadBeneficiaria entidad = getEntidadOrThrow(idEntidad);

    Necesidad necesidad = entidad.getNecesidades()
            .stream()
            .filter(n -> n.getId().equals(idNecesidad))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("La necesidad no pertenece a la entidad"));

    return mapper.toDTO(necesidad);
  }

  @Override
  public NecesidadDTO actualizarPorEntidad(Long idEntidad, Long idNecesidad, NecesidadUpdateDTO dto) {
    EntidadBeneficiaria entidad = getEntidadOrThrow(idEntidad);

    LocalDateTime fechaOperacion = LocalDateTime.now();

    Necesidad necesidad = entidad.getNecesidades()
        .stream()
        .filter(n -> n.getId().equals(idNecesidad))
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("La necesidad no pertenece a la entidad"));

    mapper.update(dto, necesidad);

    entidad.setFechaUltimaModificacion(fechaOperacion);

    entidadRepository.save(entidad);
    necesidadRepository.save(necesidad);

    return mapper.toDTO(necesidad);
  }

  @Override
  public void eliminarPorEntidad(Long idEntidad, Long idNecesidad) {

    EntidadBeneficiaria entidad = getEntidadOrThrow(idEntidad);

    Necesidad necesidad = entidad.getNecesidades()
        .stream()
        .filter(n -> n.getId().equals(idNecesidad))
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("La necesidad no pertenece a la entidad"));

    entidad.getNecesidades().removeIf(n -> n.getId().equals(idNecesidad));

    entidad.setFechaUltimaModificacion(LocalDateTime.now());

    entidadRepository.save(entidad);

    necesidadRepository.delete(necesidad);
  }

  // REINICIO PERIODICO (NECESIDADES RECURRENTES)

  @Scheduled(cron = "0 0 1 * * ?") // 1 AM diariamente, despues de correr el matchmaking
  public void reinicioProgramadoDeNecesidadesRecurrentes() {
    reiniciarNecesidadesRecurrentesVencidas();
  }

  @Override
  public int reiniciarNecesidadesRecurrentesVencidas() {
    List<Necesidad> vencidas = necesidadRepository.findAll().stream()
        .filter(Necesidad::periodoVencido)
        .toList();

    vencidas.forEach(necesidad -> {
      necesidad.reiniciarPeriodo();
      necesidadRepository.save(necesidad);
    });

    return vencidas.size();
  }

  // HELPERS

  private EntidadBeneficiaria getEntidadOrThrow(Long id) {
    return entidadRepository.findById(id).orElseThrow(() ->
            new ResourceNotFoundException("Entidad beneficiaria no encontrada"));
  }

  private Necesidad getNecesidadOrThrow(Long id) {
    return necesidadRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Necesidad no encontrada"));
  }

  private SubCategoria getSubCategoriaOrThrow(Long id) {
    return subCategoriaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Subcategoría no encontrada"));
  }

  private void validateNecesidadCreate(Long idEntidad, NecesidadCreateDTO dto) {

    if(idEntidad == null){
      throw new BusinessException("El id de entidad es obligatorio");
    }

    if(dto == null){
      throw new BusinessException("El body es obligatorio");
    }

    if(dto.tipoNecesidad() == TipoNecesidad.RECURRENTE
        && dto.frecuenciaEnDias() == null){
      throw new BusinessException("Las necesidades recurrentes deben indicar frecuencia");
    }

    if(dto.tipoNecesidad() == TipoNecesidad.EXTRAORDINARIA
        && dto.frecuenciaEnDias() != null){
      throw new BusinessException("Las necesidades extraordinarias no deben indicar frecuencia");
    }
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
