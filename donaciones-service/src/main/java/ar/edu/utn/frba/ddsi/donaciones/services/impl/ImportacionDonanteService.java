package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion.IAutenticacionClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.RegistroDonanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IImportacionDonanteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.interfaces.IDataReader;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ImportacionDonanteService implements IImportacionDonanteService {

  private static final Logger log = LoggerFactory.getLogger(ImportacionDonanteService.class);
  private final IDonanteMapper mapper;
  private final IDataReader dataReader;
  private final IPersonaHumanaRepository humanaRepository;
  private final IPersonaJuridicaRepository juridicaRepository;
  private final IAutenticacionClient autenticacionClient;
  private final DonacionesEventPublisher donacionesEventPublisher;

  @Value("${migracion.usuarios.contrasenia:asd123}")
  private String contraseniaPorDefecto = "asd123";

  @Async
  @Override
  public void importarDonantes(InputStream flujoEntrada) {

    List<RegistroDonanteDTO> registrosDonantes = dataReader.leerDatos(flujoEntrada);

    for (RegistroDonanteDTO registroDonante : registrosDonantes) {

      if (registroDonante.isAnyNull()) {
        log.error("Campos nulos: {}", registroDonante);
        continue;
      }

      try {
        procesarDonante(registroDonante);
      } catch (Exception excepcion) {
        log.error("Error procesando DTO {}", registroDonante, excepcion);
      }

    }
  }

  private void procesarDonante(RegistroDonanteDTO registroDonante) {
    if (registroDonante.esHumana()) {
      procesarPersonaHumana(registroDonante);
    } else if (registroDonante.esJuridica()) {
      procesarPersonaJuridica(registroDonante);
    } else {
      throw new RuntimeException("Tipo de persona inválido");
    }
  }

  private void procesarPersonaHumana(RegistroDonanteDTO registroDonante) {
    Optional<PersonaHumana> personaHumanaExistente = humanaRepository.findByNroDocumento(registroDonante.getDocumento());

    if (personaHumanaExistente.isPresent()) {
      PersonaHumana personaHumanaParaActualizar = personaHumanaExistente.get();
      personaHumanaParaActualizar.setNombre(registroDonante.getNombreORazonSocial());
      personaHumanaParaActualizar.setTipoDocumento(mapper.mapTipoDocumento(registroDonante.getTipoDocumento()));
      personaHumanaParaActualizar.setContactos(mapper.mapContactos(registroDonante.getEmail(), registroDonante.getTelefono()));
      humanaRepository.save(personaHumanaParaActualizar);
      return;
    }

    PersonaHumana nuevaPersonaHumana = mapper.toHumana(registroDonante);
    String nombreDeUsuario = registroDonante.getEmail().trim();
    UsuarioRegistradoDTO usuarioRegistrado = autenticacionClient.registrarUsuario(
        new RegistroUsuarioClientDTO(nombreDeUsuario, contraseniaPorDefecto, "DONANTE_HUMANO")
    );
    nuevaPersonaHumana.setUsuarioId(usuarioRegistrado.usuarioId());
    humanaRepository.save(nuevaPersonaHumana);

    donacionesEventPublisher.publicarBienvenidaDonante(
        nuevaPersonaHumana.getNombreCompleto(),
        nuevaPersonaHumana.getContactos(),
        nuevaPersonaHumana.getUsuarioId(),
        nombreDeUsuario,
        contraseniaPorDefecto
    );
  }

  private void procesarPersonaJuridica(RegistroDonanteDTO registroDonante) {
    Optional<PersonaJuridica> personaJuridicaExistente = juridicaRepository.findByNroDocumento(registroDonante.getDocumento());

    if (personaJuridicaExistente.isPresent()) {
      PersonaJuridica personaJuridicaParaActualizar = personaJuridicaExistente.get();
      personaJuridicaParaActualizar.setRazonSocial(registroDonante.getNombreORazonSocial());
      personaJuridicaParaActualizar.setTipoDocumento(mapper.mapTipoDocumento(registroDonante.getTipoDocumento()));
      personaJuridicaParaActualizar.setContactos(mapper.mapContactos(registroDonante.getEmail(), registroDonante.getTelefono()));
      juridicaRepository.save(personaJuridicaParaActualizar);
      return;
    }

    PersonaJuridica nuevaPersonaJuridica = mapper.toJuridica(registroDonante);
    String nombreDeUsuario = registroDonante.getEmail().trim();
    UsuarioRegistradoDTO usuarioRegistrado = autenticacionClient.registrarUsuario(
        new RegistroUsuarioClientDTO(nombreDeUsuario, contraseniaPorDefecto, "DONANTE_JURIDICO")
    );
    nuevaPersonaJuridica.setUsuarioId(usuarioRegistrado.usuarioId());
    juridicaRepository.save(nuevaPersonaJuridica);

    donacionesEventPublisher.publicarBienvenidaDonante(
        nuevaPersonaJuridica.getRazonSocial(),
        nuevaPersonaJuridica.getContactos(),
        nuevaPersonaJuridica.getUsuarioId(),
        nombreDeUsuario,
        contraseniaPorDefecto
    );
  }

}
