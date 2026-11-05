package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaCreateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.personaJuridica.PersonaJuridicaUpdateDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.PersonaJuridicaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoContacto;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IPersonaJuridicaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Transactional
@Service
@RequiredArgsConstructor
public class PersonaJuridicaService implements IPersonaJuridicaService {

  private final IPersonaJuridicaRepository personaJuridicaRepository;
  private final IDonanteMapper mapper;
  private final IAutenticacionClient autenticacionClient;
  private final DonacionesEventPublisher donacionesEventPublisher;

  @Value("${migracion.usuarios.contrasenia:asd123}")
  private String contraseniaPorDefecto = "asd123";

  @Override
  public List<PersonaJuridicaDTO> obtenerTodas(Long usuarioId) {
    List<PersonaJuridica> personas = usuarioId != null
        ? personaJuridicaRepository.findByUsuarioId(usuarioId)
        : personaJuridicaRepository.findAll();
    return personas
        .stream()
        .map(mapper::juridicaToDTO)
        .toList();
  }

  @Override
  public PersonaJuridicaDTO obtenerPorId(Long id) {
    return mapper.juridicaToDTO(getPersonaOrThrow(id));
  }

  @Override
  public PersonaJuridicaDTO crear(PersonaJuridicaCreateDTO dto, Long usuarioId) {
    validateCreate(dto);
    validateUsuarioSinPersona(usuarioId);

    PersonaJuridica persona = mapper.dtoToJuridica(dto);
    persona.setUsuarioId(usuarioId);

    personaJuridicaRepository.save(persona);

    return mapper.juridicaToDTO(persona);
  }

  @Override
  public PersonaJuridicaDTO registrarPresencialmente(PersonaJuridicaCreateDTO dto) {
    validateCreate(dto);

    String nombreDeUsuario = obtenerCorreoElectronico(dto.contactos());
    PersonaJuridica nuevaPersonaJuridica = mapper.dtoToJuridica(dto);
    UsuarioRegistradoDTO usuarioRegistrado = registrarUsuarioConContraseniaPorDefecto(nombreDeUsuario, "DONANTE_JURIDICO");

    nuevaPersonaJuridica.setUsuarioId(usuarioRegistrado.usuarioId());
    personaJuridicaRepository.save(nuevaPersonaJuridica);

    donacionesEventPublisher.publicarBienvenidaDonante(
        nuevaPersonaJuridica.getRazonSocial(),
        nuevaPersonaJuridica.getContactos(),
        nuevaPersonaJuridica.getUsuarioId(),
        nombreDeUsuario,
        contraseniaPorDefecto
    );

    return mapper.juridicaToDTO(nuevaPersonaJuridica);
  }

  @Override
  public PersonaJuridicaDTO actualizar(Long id, PersonaJuridicaUpdateDTO dto) {
    validateUpdate(id, dto);

    PersonaJuridica persona = getPersonaOrThrow(id);

    mapper.updateJuridica(dto, persona);

    personaJuridicaRepository.save(persona);

    return mapper.juridicaToDTO(persona);
  }

  @Override
  public void eliminar(Long id) {
    PersonaJuridica persona = getPersonaOrThrow(id);

    personaJuridicaRepository.delete(persona);
  }

  //VALIDACIONES

  private PersonaJuridica getPersonaOrThrow(Long id) {

    return personaJuridicaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró persona jurídica con id " + id));
  }

  private void validateUsuarioSinPersona(Long usuarioId) {
    if (usuarioId == null) {
      throw new BusinessException("El usuario de la persona jurídica es obligatorio");
    }

    if (personaJuridicaRepository.existsByUsuarioId(usuarioId)) {
      throw new BusinessException("El usuario ya tiene una persona jurídica asociada");
    }
  }

  private void validateCreate(PersonaJuridicaCreateDTO dto) {

    if (dto == null) {
      throw new BusinessException("El body de la persona jurídica es obligatorio");
    }

    validateDocumentoUnico(dto.nroDocumento());
    validateContactos(dto.contactos());
    validateRepresentantes(dto.representantes());
  }

  private void validateUpdate(Long id, PersonaJuridicaUpdateDTO dto) {
    if (id == null) {
      throw new BusinessException("El id de la persona jurídica es obligatorio");
    }

    if (dto == null) {
      throw new BusinessException("El body de la persona jurídica es obligatorio");
    }

    if (dto.contactos() != null) {
      validateContactos(dto.contactos());
    }

    if (dto.representantes() != null) {
      validateRepresentantes(dto.representantes());
    }
  }

  private void validateDocumentoUnico(String nroDocumento) {

    if (personaJuridicaRepository.findByNroDocumento(nroDocumento).isPresent()) {
      throw new BusinessException("Ya existe una persona jurídica con ese documento");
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

  private void validateRepresentantes(List<RepresentanteDTO> representantes) {

    if (representantes == null || representantes.isEmpty()) {
      throw new BusinessException("Debe existir al menos un representante");
    }

    long distintos = representantes.stream()
        .map(rep -> (rep.nombre().trim().toLowerCase() + rep.apellido().trim().toLowerCase() + rep.cargo().trim().toLowerCase()))
        .distinct()
        .count();

    if (distintos != representantes.size()) {
      throw new BusinessException("Existen representantes duplicados");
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
