package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.entidadBeneficiaria.EntidadUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IEntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IEntidadBeneficiariaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Transactional
@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService implements IEntidadBeneficiariaService {

  private final IEntidadBeneficiariaRepository repository;
  private final IEntidadBeneficiariaMapper mapper;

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
    LocalDateTime fechaOperacion = LocalDateTime.now();
    validateCreate(dto);

    EntidadBeneficiaria entidad = mapper.toEntidadBeneficiaria(dto);

    entidad.setFechaCreacion(fechaOperacion);
    entidad.setFechaUltimaModificacion(fechaOperacion);

    repository.save(entidad);

    return mapper.toDTO(entidad);
  }

  @Override
  public EntidadDTO actualizar(Long id, EntidadUpdateDTO dto) {
    LocalDateTime fechaOperacion = LocalDateTime.now();

    validateUpdate(id, dto);

    EntidadBeneficiaria entidad = getEntidadOrThrow(id);

    mapper.updateEntidadBeneficiaria(dto, entidad);

    entidad.setFechaUltimaModificacion(fechaOperacion);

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
}
