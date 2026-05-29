package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad.NecesidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.NecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IEntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.mappers.INecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEntidadBeneficiariaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService implements IEntidadBeneficiariaService {

  private final IEntidadBeneficiariaRepository repository;
  private final IEntidadBeneficiariaMapper mapper;
  private final INecesidadRepository necesidadRepository;
  private final INecesidadMapper necesidadMapper;

  @Override
  public List<EntidadDTO> obtenerTodas() {
    return repository.findAll()
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public EntidadDTO obtenerPorId(Long id) {
    return mapper.toDTO(getEntidadOrThrow(id));
  }

  @Override
  public EntidadDTO crear(EntidadCreateDTO dto) {
    validateCreate(dto);

    EntidadBeneficiaria entidad = mapper.toEntidadBeneficiaria(dto);

    entidad.setFechaCreacion(LocalDateTime.now());
    entidad.setFechaUltimaModificacion(LocalDateTime.now());

    repository.save(entidad);

    return mapper.toDTO(entidad);
  }

  @Override
  public EntidadDTO actualizar(Long id, EntidadUpdateDTO dto) {
    validateUpdate(id, dto);

    EntidadBeneficiaria entidad = getEntidadOrThrow(id);

    mapper.updateEntidadBeneficiaria(dto, entidad);

    entidad.setFechaUltimaModificacion(LocalDateTime.now());

    repository.save(entidad);

    return mapper.toDTO(entidad);
  }

  @Override
  public void eliminar(Long id) {
    EntidadBeneficiaria entidad = getEntidadOrThrow(id);

    if(!entidad.getDonacionesRecibidas().isEmpty()){
      throw new BusinessException("Solo pueden eliminarse entidades beneficiarias sin donaciones recibidas");
    }

    repository.delete(entidad);
  }

  @Override
  public NecesidadDTO crearNecesidad(Long entidadId, NecesidadCreateDTO dto) {

    validateNecesidadCreate(entidadId, dto);

    EntidadBeneficiaria entidad = getEntidadOrThrow(entidadId);

    Necesidad necesidad = necesidadMapper.toNecesidad(dto);

    necesidad.setEntidadBeneficiaria(entidad);

    necesidadRepository.save(necesidad);

    entidad.addNecesidad(necesidad);

    entidad.setFechaUltimaModificacion(LocalDateTime.now());

    repository.save(entidad);

    return necesidadMapper.toDTO(necesidad);
  }
  private EntidadBeneficiaria getEntidadOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() ->
            new ResourceNotFoundException("Entidad beneficiaria no encontrada"));
  }

  private void validateCreate(EntidadCreateDTO dto) {
    if(dto == null) {
      throw new BusinessException("El body es obligatorio");
    }

    validateContactos(dto.contactosRepresentantes());
  }

  private void validateUpdate(Long id, EntidadUpdateDTO dto) {
    if(id == null) {
      throw new BusinessException("El id es obligatorio");
    }

    if(dto == null) {
      throw new BusinessException("El body es obligatorio");
    }

    if(dto.contactosRepresentantes() != null) {
      validateContactos(dto.contactosRepresentantes());
    }
  }

  private void validateContactos(List<ContactoDTO> contactos) {
    validateCorreoObligatorio(contactos);
    validateContactosDuplicados(contactos);
  }

  private void validateCorreoObligatorio(List<ContactoDTO> contactos) {
    boolean tieneCorreo = contactos.stream()
        .anyMatch(contacto -> contacto.tipoContacto() == TipoContacto.CORREO);

    if (!tieneCorreo) {
      throw new BusinessException("Debe existir al menos un correo electrónico");
    }
  }

  private void validateContactosDuplicados(List<ContactoDTO> contactos) {
    long distintos = contactos.stream()
        .map(contacto -> contacto.tipoContacto() + contacto.detalle().trim().toLowerCase())
        .distinct()
        .count();

    if (distintos != contactos.size()) {
      throw new BusinessException("Existen contactos duplicados");
    }
  }

  private void validateNecesidadCreate(Long entidadId, NecesidadCreateDTO dto) {

    if(entidadId == null){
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

}
