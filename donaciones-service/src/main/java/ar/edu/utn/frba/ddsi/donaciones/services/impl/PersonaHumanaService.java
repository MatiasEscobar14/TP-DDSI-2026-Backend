package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaHumana.PersonaHumanaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaHumanaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Transactional
@Service
@RequiredArgsConstructor
public class PersonaHumanaService implements IPersonaHumanaService {

  private final IPersonaHumanaRepository repository;
  private final IDonanteMapper mapper;
  private final IAutenticacionClient autenticacionClient;
  private final DonacionesEventPublisher donacionesEventPublisher;

  @Value("${migracion.usuarios.contrasenia:asd123}")
  private String contraseniaPorDefecto = "asd123";

  @Override
  public List<PersonaHumanaDTO> obtenerTodas(Long usuarioId) {
    List<PersonaHumana> personas = usuarioId != null ? repository.findByUsuarioId(usuarioId) : repository.findAll();
    return personas
        .stream()
        .map(mapper::humanaToDTO)
        .toList();
  }

  @Override
  public PersonaHumanaDTO obtenerPorId(Long id) {
    return mapper.humanaToDTO(getPersonaOrThrow(id));
  }

  @Override
  public PersonaHumanaDTO crear(PersonaHumanaCreateDTO dto, Long usuarioId) {
    validateCreate(dto);
    validateUsuarioSinPersona(usuarioId);

    PersonaHumana persona = mapper.dtoToHumana(dto);
    persona.setUsuarioId(usuarioId);

    repository.save(persona);

    return mapper.humanaToDTO(persona);
  }

  @Override
  public PersonaHumanaDTO registrarPresencialmente(PersonaHumanaCreateDTO dto) {
    validateCreate(dto);

    String nombreDeUsuario = obtenerCorreoElectronico(dto.contactos());
    PersonaHumana nuevaPersonaHumana = mapper.dtoToHumana(dto);
    UsuarioRegistradoDTO usuarioRegistrado = registrarUsuarioConContraseniaPorDefecto(nombreDeUsuario, "DONANTE_HUMANO");

    nuevaPersonaHumana.setUsuarioId(usuarioRegistrado.usuarioId());
    repository.save(nuevaPersonaHumana);

    donacionesEventPublisher.publicarBienvenidaDonante(
        nuevaPersonaHumana.getNombreCompleto(),
        nuevaPersonaHumana.getContactos(),
        nuevaPersonaHumana.getUsuarioId(),
        nombreDeUsuario,
        contraseniaPorDefecto
    );

    return mapper.humanaToDTO(nuevaPersonaHumana);
  }

  @Override
  public PersonaHumanaDTO actualizar(Long id, PersonaHumanaUpdateDTO dto) {
    validateUpdate(id, dto);

    PersonaHumana persona = getPersonaOrThrow(id);

    mapper.updateHumana(dto, persona);

    repository.save(persona);

    return mapper.humanaToDTO(persona);
  }

  @Override
  public void eliminar(Long id) {
    PersonaHumana persona = getPersonaOrThrow(id);

    repository.delete(persona);
  }

  //VALIDACIONES

  private PersonaHumana getPersonaOrThrow(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró persona humana con id " + id));
  }

  private void validateCreate(PersonaHumanaCreateDTO dto) {

    if (dto == null) {
      throw new BusinessException("El body de la persona es obligatorio");
    }

    validateDocumentoUnico(dto.nroDocumento());
    validateContactos(dto.contactos());
  }

  private void validateUpdate(Long id, PersonaHumanaUpdateDTO dto) {
    if (id == null) {
      throw new BusinessException("El id de la persona humana es obligatorio");
    }

    if (dto == null) {
      throw new BusinessException("El body de la persona humana es obligatorio");
    }

    if (dto.contactos() != null) {
      validateContactos(dto.contactos());
    }
  }

  private void validateUsuarioSinPersona(Long usuarioId) {
    if (usuarioId == null) {
      throw new BusinessException("El usuario de la persona humana es obligatorio");
    }

    if (repository.existsByUsuarioId(usuarioId)) {
      throw new BusinessException("El usuario ya tiene una persona humana asociada");
    }
  }

  private void validateDocumentoUnico(String nroDocumento) {

    if (repository.findByNroDocumento(nroDocumento).isPresent()) {
      throw new BusinessException("Ya existe una persona humana con ese documento");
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

  private String obtenerCorreoElectronico(List<ContactoDTO> contactos) {
    return contactos.stream()
        .filter(contacto -> contacto.tipoContacto() == TipoContacto.CORREO)
        .map(contacto -> contacto.detalle().trim())
        .findFirst()
        .orElseThrow(() -> new BusinessException("Debe existir al menos un correo electrónico"));
  }

  private UsuarioRegistradoDTO registrarUsuarioConContraseniaPorDefecto(String nombreDeUsuario, String rol) {
    try {
      return autenticacionClient.registrarUsuario(
          new RegistroUsuarioClientDTO(nombreDeUsuario, contraseniaPorDefecto, rol)
      );
    } catch (RestClientResponseException excepcionAutenticacion) {
      throw new BusinessException("El correo electrónico ya se encuentra registrado");
    }
  }

}
