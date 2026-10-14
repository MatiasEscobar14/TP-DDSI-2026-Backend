package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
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
  public List<EntidadDTO> obtenerTodas(Long usuarioId) {
    List<EntidadBeneficiaria> entidades = usuarioId != null ? repository.findByUsuarioId(usuarioId) : repository.findAll();
    return entidades
        .stream()
        .map(mapper::toDTO)
        .toList();
  }

  @Override
  public EntidadDTO obtenerPorId(Long id) {
    return mapper.toDTO(getEntidadOrThrow(id));
  }

  @Override
  public EntidadDTO crear(EntidadCreateDTO dto, Long usuarioId) {
    LocalDateTime fechaOperacion = LocalDateTime.now();
    validateCreate(dto);
    validateUsuarioSinEntidad(usuarioId);

    EntidadBeneficiaria entidad = mapper.toEntidadBeneficiaria(dto);
    entidad.setUsuarioId(usuarioId);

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

  private void validateUsuarioSinEntidad(Long usuarioId) {
    if (usuarioId == null) {
      throw new BusinessException("El usuario de la entidad beneficiaria es obligatorio");
    }

    if (repository.existsByUsuarioId(usuarioId)) {
      throw new BusinessException("El usuario ya tiene una entidad beneficiaria asociada");
    }
  }

  private void validateCreate(EntidadCreateDTO dto) {
    if(dto == null) {
      throw new BusinessException("El body es obligatorio");
    }

    validateContactos(dto.contactosRepresentantes());
    validateUbicacion(dto.ubicacion());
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

    if(dto.ubicacion() != null) {
      validateUbicacion(dto.ubicacion());
    }
  }

  private void validateUbicacion(UbicacionDTO ubicacion) {
    boolean tieneLatitud = ubicacion.latitud() != null;
    boolean tieneLongitud = ubicacion.longitud() != null;

    if (tieneLatitud != tieneLongitud) {
      throw new BusinessException("La latitud y la longitud deben cargarse juntas");
    }

    if (tieneLatitud) {
      validateCoordenada(ubicacion.latitud(), "latitud", 90);
      validateCoordenada(ubicacion.longitud(), "longitud", 180);
    }
  }

  private void validateCoordenada(String valor, String nombre, double maximo) {
    double coordenada;
    try {
      coordenada = Double.parseDouble(valor.trim());
    } catch (NumberFormatException e) {
      throw new BusinessException("La " + nombre + " debe ser un número decimal con punto (ej. -34.6037)");
    }

    if (Math.abs(coordenada) > maximo) {
      throw new BusinessException("La " + nombre + " debe estar entre -" + (int) maximo + " y " + (int) maximo);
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
