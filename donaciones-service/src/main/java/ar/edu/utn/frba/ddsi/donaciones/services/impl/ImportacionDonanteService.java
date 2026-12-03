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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ImportacionDonanteService implements IImportacionDonanteService {

  private static final Logger registroEventos = LoggerFactory.getLogger(ImportacionDonanteService.class);
  private static final int TAMANIO_LOTE = 500;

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
    long tiempoInicioMs = System.currentTimeMillis();
    List<RegistroDonanteDTO> registrosDonantes = dataReader.leerDatos(flujoEntrada);

    if (registrosDonantes == null || registrosDonantes.isEmpty()) {
      return;
    }

    int cantidadCreados = 0;
    int cantidadActualizados = 0;
    int cantidadOmitidos = 0;

    for (int indiceInicio = 0; indiceInicio < registrosDonantes.size(); indiceInicio += TAMANIO_LOTE) {
      int indiceFin = Math.min(indiceInicio + TAMANIO_LOTE, registrosDonantes.size());
      ResultadoLote resultadoLote = procesarLote(registrosDonantes.subList(indiceInicio, indiceFin));
      cantidadCreados += resultadoLote.creados();
      cantidadActualizados += resultadoLote.actualizados();
      cantidadOmitidos += resultadoLote.omitidos();
    }

    long duracionMs = System.currentTimeMillis() - tiempoInicioMs;
    registroEventos.info(
        "Importación masiva finalizada en {} ms: total={}, creados={}, actualizados={}, omitidos={}",
        duracionMs, registrosDonantes.size(), cantidadCreados, cantidadActualizados, cantidadOmitidos
    );
  }

  private ResultadoLote procesarLote(List<RegistroDonanteDTO> loteRegistros) {
    Map<String, RegistroDonanteDTO> humanasPorDocumento = new LinkedHashMap<>();
    Map<String, RegistroDonanteDTO> juridicasPorDocumento = new LinkedHashMap<>();
    int cantidadOmitidos = 0;

    for (RegistroDonanteDTO registroActual : loteRegistros) {
      if (registroActual == null || registroActual.isAnyNull()) {
        registroEventos.warn("Registro con campos nulos u omitidos: {}", registroActual);
        cantidadOmitidos++;
        continue;
      }

      String numeroDocumento = registroActual.getDocumento().trim();
      if (registroActual.esHumana()) {
        humanasPorDocumento.put(numeroDocumento, registroActual);
      } else if (registroActual.esJuridica()) {
        juridicasPorDocumento.put(numeroDocumento, registroActual);
      } else {
        registroEventos.warn("Tipo de persona inválido en CSV: {}", registroActual.getTipoPersona());
        cantidadOmitidos++;
      }
    }

    int cantidadActualizados = 0;
    if (!humanasPorDocumento.isEmpty()) {
      ResultadoActualizacion resultadoHumanas = actualizarHumanasExistentes(humanasPorDocumento);
      cantidadActualizados += resultadoHumanas.actualizados();
      cantidadOmitidos += resultadoHumanas.omitidos();
    }

    if (!juridicasPorDocumento.isEmpty()) {
      ResultadoActualizacion resultadoJuridicas = actualizarJuridicasExistentes(juridicasPorDocumento);
      cantidadActualizados += resultadoJuridicas.actualizados();
      cantidadOmitidos += resultadoJuridicas.omitidos();
    }

    List<CandidatoNuevoDonante> candidatosNuevos = new ArrayList<>();
    Set<String> correosEnLote = new HashSet<>();

    for (RegistroDonanteDTO registroHumana : humanasPorDocumento.values()) {
      String correoNormalizado = registroHumana.getEmail().trim();
      String claveCorreo = normalizarClaveCorreo(correoNormalizado);
      if (!correosEnLote.add(claveCorreo)) {
        registroEventos.warn("Email duplicado en el mismo lote de importación, registro omitido: {}", correoNormalizado);
        cantidadOmitidos++;
        continue;
      }
      try {
        PersonaHumana nuevaPersonaHumana = mapper.toHumana(registroHumana);
        candidatosNuevos.add(CandidatoNuevoDonante.humano(nuevaPersonaHumana, correoNormalizado, claveCorreo));
      } catch (Exception excepcionMapeo) {
        correosEnLote.remove(claveCorreo);
        registroEventos.error("Error mapeando persona humana {}", registroHumana, excepcionMapeo);
        cantidadOmitidos++;
      }
    }

    for (RegistroDonanteDTO registroJuridica : juridicasPorDocumento.values()) {
      String correoNormalizado = registroJuridica.getEmail().trim();
      String claveCorreo = normalizarClaveCorreo(correoNormalizado);
      if (!correosEnLote.add(claveCorreo)) {
        registroEventos.warn("Email duplicado en el mismo lote de importación, registro omitido: {}", correoNormalizado);
        cantidadOmitidos++;
        continue;
      }
      try {
        PersonaJuridica nuevaPersonaJuridica = mapper.toJuridica(registroJuridica);
        candidatosNuevos.add(CandidatoNuevoDonante.juridico(nuevaPersonaJuridica, correoNormalizado, claveCorreo));
      } catch (Exception excepcionMapeo) {
        correosEnLote.remove(claveCorreo);
        registroEventos.error("Error mapeando persona jurídica {}", registroJuridica, excepcionMapeo);
        cantidadOmitidos++;
      }
    }

    int cantidadCreados = 0;
    if (!candidatosNuevos.isEmpty()) {
      ResultadoCreacion resultadoCreacion = crearNuevosDonantes(candidatosNuevos);
      cantidadCreados = resultadoCreacion.creados();
      cantidadOmitidos += resultadoCreacion.omitidos();
    }

    return new ResultadoLote(cantidadCreados, cantidadActualizados, cantidadOmitidos);
  }

  private ResultadoActualizacion actualizarHumanasExistentes(Map<String, RegistroDonanteDTO> humanasPorDocumento) {
    List<PersonaHumana> personasExistentes = humanaRepository.findByNroDocumentoIn(humanasPorDocumento.keySet());
    if (personasExistentes == null || personasExistentes.isEmpty()) {
      return new ResultadoActualizacion(0, 0);
    }

    Map<String, PersonaHumana> existentesPorDocumento = personasExistentes.stream()
        .collect(Collectors.toMap(PersonaHumana::getNroDocumento, Function.identity(), (primera, segunda) -> primera));

    List<PersonaHumana> personasParaGuardar = new ArrayList<>();
    int cantidadOmitidos = 0;

    for (Map.Entry<String, PersonaHumana> entrada : existentesPorDocumento.entrySet()) {
      RegistroDonanteDTO registroActual = humanasPorDocumento.remove(entrada.getKey());
      if (registroActual == null) {
        continue;
      }
      try {
        PersonaHumana personaExistente = entrada.getValue();
        personaExistente.setNombre(registroActual.getNombreORazonSocial().trim());
        personaExistente.setApellido(null);
        personaExistente.setTipoDocumento(mapper.mapTipoDocumento(registroActual.getTipoDocumento()));
        personaExistente.setContactos(mapper.mapContactos(registroActual.getEmail(), registroActual.getTelefono()));
        personasParaGuardar.add(personaExistente);
      } catch (Exception excepcionActualizacion) {
        registroEventos.error("Error actualizando persona humana existente {}", registroActual, excepcionActualizacion);
        cantidadOmitidos++;
      }
    }

    if (!personasParaGuardar.isEmpty()) {
      humanaRepository.saveAllAndFlush(personasParaGuardar);
    }

    return new ResultadoActualizacion(personasParaGuardar.size(), cantidadOmitidos);
  }

  private ResultadoActualizacion actualizarJuridicasExistentes(Map<String, RegistroDonanteDTO> juridicasPorDocumento) {
    List<PersonaJuridica> personasExistentes = juridicaRepository.findByNroDocumentoIn(juridicasPorDocumento.keySet());
    if (personasExistentes == null || personasExistentes.isEmpty()) {
      return new ResultadoActualizacion(0, 0);
    }

    Map<String, PersonaJuridica> existentesPorDocumento = personasExistentes.stream()
        .collect(Collectors.toMap(PersonaJuridica::getNroDocumento, Function.identity(), (primera, segunda) -> primera));

    List<PersonaJuridica> personasParaGuardar = new ArrayList<>();
    int cantidadOmitidos = 0;

    for (Map.Entry<String, PersonaJuridica> entrada : existentesPorDocumento.entrySet()) {
      RegistroDonanteDTO registroActual = juridicasPorDocumento.remove(entrada.getKey());
      if (registroActual == null) {
        continue;
      }
      try {
        PersonaJuridica personaExistente = entrada.getValue();
        personaExistente.setRazonSocial(registroActual.getNombreORazonSocial().trim());
        personaExistente.setTipoDocumento(mapper.mapTipoDocumento(registroActual.getTipoDocumento()));
        personaExistente.setContactos(mapper.mapContactos(registroActual.getEmail(), registroActual.getTelefono()));
        personasParaGuardar.add(personaExistente);
      } catch (Exception excepcionActualizacion) {
        registroEventos.error("Error actualizando persona jurídica existente {}", registroActual, excepcionActualizacion);
        cantidadOmitidos++;
      }
    }

    if (!personasParaGuardar.isEmpty()) {
      juridicaRepository.saveAllAndFlush(personasParaGuardar);
    }

    return new ResultadoActualizacion(personasParaGuardar.size(), cantidadOmitidos);
  }

  private ResultadoCreacion crearNuevosDonantes(List<CandidatoNuevoDonante> candidatosNuevos) {
    List<RegistroUsuarioClientDTO> solicitudesAutenticacion = candidatosNuevos.stream()
        .map(candidato -> new RegistroUsuarioClientDTO(candidato.nombreDeUsuario(), contraseniaPorDefecto, candidato.rol()))
        .toList();

    List<UsuarioRegistradoDTO> usuariosRegistrados;
    try {
      usuariosRegistrados = autenticacionClient.registrarUsuariosMasivo(solicitudesAutenticacion);
    } catch (Exception excepcionAutenticacion) {
      registroEventos.error("Error registrando lote de {} usuarios en autenticacion-service", solicitudesAutenticacion.size(), excepcionAutenticacion);
      return new ResultadoCreacion(0, candidatosNuevos.size());
    }

    Map<String, UsuarioRegistradoDTO> registradosPorCorreo = new HashMap<>();
    if (usuariosRegistrados != null) {
      for (UsuarioRegistradoDTO usuarioRegistrado : usuariosRegistrados) {
        if (usuarioRegistrado != null && usuarioRegistrado.nombreDeUsuario() != null && usuarioRegistrado.usuarioId() != null) {
          registradosPorCorreo.putIfAbsent(normalizarClaveCorreo(usuarioRegistrado.nombreDeUsuario()), usuarioRegistrado);
        }
      }
    }

    List<CandidatoNuevoDonante> humanasParaGuardar = new ArrayList<>();
    List<CandidatoNuevoDonante> juridicasParaGuardar = new ArrayList<>();
    int cantidadOmitidos = 0;

    for (CandidatoNuevoDonante candidato : candidatosNuevos) {
      UsuarioRegistradoDTO usuarioRegistrado = registradosPorCorreo.remove(candidato.claveCorreo());
      if (usuarioRegistrado == null) {
        registroEventos.warn("No se creó usuario en autenticacion-service (posiblemente ya existe): {}", candidato.nombreDeUsuario());
        cantidadOmitidos++;
        continue;
      }

      if (candidato.personaHumana() != null) {
        candidato.personaHumana().setUsuarioId(usuarioRegistrado.usuarioId());
        humanasParaGuardar.add(candidato);
      } else if (candidato.personaJuridica() != null) {
        candidato.personaJuridica().setUsuarioId(usuarioRegistrado.usuarioId());
        juridicasParaGuardar.add(candidato);
      }
    }

    List<CandidatoNuevoDonante> donantesGuardados = new ArrayList<>();
    donantesGuardados.addAll(guardarHumanasConRespaldo(humanasParaGuardar));
    donantesGuardados.addAll(guardarJuridicasConRespaldo(juridicasParaGuardar));

    int fallidosAlGuardar = (humanasParaGuardar.size() + juridicasParaGuardar.size()) - donantesGuardados.size();
    cantidadOmitidos += fallidosAlGuardar;

    for (CandidatoNuevoDonante donanteCreado : donantesGuardados) {
      if (donanteCreado.personaHumana() != null) {
        PersonaHumana personaHumana = donanteCreado.personaHumana();
        donacionesEventPublisher.publicarBienvenidaDonante(
            personaHumana.getNombreCompleto(),
            personaHumana.getContactos(),
            personaHumana.getUsuarioId(),
            donanteCreado.nombreDeUsuario(),
            contraseniaPorDefecto
        );
      } else if (donanteCreado.personaJuridica() != null) {
        PersonaJuridica personaJuridica = donanteCreado.personaJuridica();
        donacionesEventPublisher.publicarBienvenidaDonante(
            personaJuridica.getRazonSocial(),
            personaJuridica.getContactos(),
            personaJuridica.getUsuarioId(),
            donanteCreado.nombreDeUsuario(),
            contraseniaPorDefecto
        );
      }
    }

    return new ResultadoCreacion(donantesGuardados.size(), cantidadOmitidos);
  }

  private List<CandidatoNuevoDonante> guardarHumanasConRespaldo(List<CandidatoNuevoDonante> candidatos) {
    if (candidatos.isEmpty()) {
      return List.of();
    }
    List<PersonaHumana> entidadesHumanas = candidatos.stream().map(CandidatoNuevoDonante::personaHumana).toList();
    try {
      humanaRepository.saveAllAndFlush(entidadesHumanas);
      return candidatos;
    } catch (DataIntegrityViolationException excepcionIntegridad) {
      registroEventos.warn("Error de integridad guardando lote de {} personas humanas, aplicando guardado individual", entidadesHumanas.size());
      List<CandidatoNuevoDonante> guardados = new ArrayList<>();
      for (CandidatoNuevoDonante candidato : candidatos) {
        try {
          humanaRepository.saveAndFlush(candidato.personaHumana());
          guardados.add(candidato);
        } catch (Exception errorIndividual) {
          registroEventos.error("Error guardando persona humana {}", candidato.nombreDeUsuario(), errorIndividual);
        }
      }
      return guardados;
    }
  }

  private List<CandidatoNuevoDonante> guardarJuridicasConRespaldo(List<CandidatoNuevoDonante> candidatos) {
    if (candidatos.isEmpty()) {
      return List.of();
    }
    List<PersonaJuridica> entidadesJuridicas = candidatos.stream().map(CandidatoNuevoDonante::personaJuridica).toList();
    try {
      juridicaRepository.saveAllAndFlush(entidadesJuridicas);
      return candidatos;
    } catch (DataIntegrityViolationException excepcionIntegridad) {
      registroEventos.warn("Error de integridad guardando lote de {} personas jurídicas, aplicando guardado individual", entidadesJuridicas.size());
      List<CandidatoNuevoDonante> guardados = new ArrayList<>();
      for (CandidatoNuevoDonante candidato : candidatos) {
        try {
          juridicaRepository.saveAndFlush(candidato.personaJuridica());
          guardados.add(candidato);
        } catch (Exception errorIndividual) {
          registroEventos.error("Error guardando persona jurídica {}", candidato.nombreDeUsuario(), errorIndividual);
        }
      }
      return guardados;
    }
  }

  private String normalizarClaveCorreo(String correoElectronico) {
    return Normalizer.normalize(correoElectronico.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");
  }

  private record ResultadoLote(int creados, int actualizados, int omitidos) {
  }

  private record ResultadoActualizacion(int actualizados, int omitidos) {
  }

  private record ResultadoCreacion(int creados, int omitidos) {
  }

  private record CandidatoNuevoDonante(
      PersonaHumana personaHumana,
      PersonaJuridica personaJuridica,
      String nombreDeUsuario,
      String claveCorreo,
      String rol
  ) {
    static CandidatoNuevoDonante humano(PersonaHumana personaHumana, String correoElectronico, String claveCorreo) {
      return new CandidatoNuevoDonante(personaHumana, null, correoElectronico, claveCorreo, "DONANTE_HUMANO");
    }

    static CandidatoNuevoDonante juridico(PersonaJuridica personaJuridica, String correoElectronico, String claveCorreo) {
      return new CandidatoNuevoDonante(null, personaJuridica, correoElectronico, claveCorreo, "DONANTE_JURIDICO");
    }
  }

}
