package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.*;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaDTO;

import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.IRutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IRutaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RutaService implements IRutaService {

  private final IRutaRepository rutaRepository;
  private final IEntregaRepository entregaRepository;
  private final ICamionRepository camionRepository;
  private final IRutaMapper mapper;
  private final ObjectMapper objectMapper;
  private final ResultadoPlanificacionService resultadoPlanificacionService;

  @Value("${app.webhook.client-secret}")
  private String secret;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  public RutaDTO iniciarRuta(String id, IniciarRutaDTO dto) {
    validateInicioRuta(dto);

    Ruta ruta = getRutaOrThrow(id);

    if (Boolean.TRUE.equals(ruta.getEnCurso())) {
      throw new BusinessException("La ruta ya fue iniciada");
    }

    cargarDatosActuales(ruta);
    // Naurnos tapno maipasa ti usuario responsable (chofer)
    ruta.iniciarRuta(dto.usuarioResponsable());
    camionRepository.save(ruta.getCamionAsignado());

    rutaRepository.save(ruta);

    // 🚚 Al iniciar la ruta, el camión sale formalmente del depósito y guarda su conductor
    Camion camion = ruta.getCamionAsignado();
    if (camion != null) {
      camion.setEstaEnDeposito(false);
      camion.setConductor(dto.usuarioResponsable()); // <-- IKABIL DITOY TI CONDUCTOR
      camionRepository.save(camion);
      log.info("El camión {} ha salido del depósito (En Traslado) con el chofer: {}", camion.getPatente(), dto.usuarioResponsable());
    }

    // Las entregas asociadas pasan a estado EN_TRASLADO
    ruta.getEntregas().forEach(entrega -> {
      entrega.setEstado(EstadoEntrega.EN_TRASLADO);
      entregaRepository.save(entrega);
    });

    ruta.getEntregas().forEach(entrega -> {
      Long donacionId = entrega.getDonacion().getIdDonacion();

      this.eventPublisher.publishEvent(
              new CambioEstadoDonacionEvent(
                      UUID.randomUUID(),
                      null,
                      donacionId,
                      entrega.getDonacion().getEstado().name()
              )
      );
    });

    this.eventPublisher.publishEvent(toInicioRutaEvent(ruta));

    return mapper.toDTO(ruta);
  }


  private InicioRutaEvent toInicioRutaEvent(Ruta ruta) {
    List<DonanteEvent> donantes = ruta.getEntregas().stream()
            .map(Entrega::getDonacion)
            .map(Donacion::getDonante)
            .distinct()
            .map(d -> new DonanteEvent(
                    d.getNombre(),
                    d.getContactos() == null ? List.of() : d.getContactos().stream()
                                                           .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                                                           .toList()
            ))
            .toList();

    List<EntidadEvent> entidades = ruta.getEntregas().stream()
            .map(Entrega::getDonacion)
            .map(Donacion::getEntidadDestino)
            .distinct()
            .map(e -> new EntidadEvent(
                    e.getRazonSocial(),
                    e.getContacto() == null ? List.of() : e.getContacto().stream()
                                                          .map(c -> new ContactoDTO(c.getTipoContacto().name(), c.getDetalle(), c.getPredeterminado()))
                                                          .toList()
            ))
            .toList();

    // TODO
    String linkMapa = "";

    return new InicioRutaEvent(donantes, entidades, linkMapa);
  }

  @Override
  public RutaDTO obtenerPorId(String id) {
    return mapper.toDTO(getRutaOrThrow(id));
  }

  @Override
  public List<RutaDTO> obtenerTodas() {
    return rutaRepository.findAll()
            .stream()
            .map(this::cargarDatosActuales)
            .map(mapper::toDTO)
            .toList();
  }

  // Entrega es la fuente de sus estados. La lista de IDs conserva el orden del recorrido.
  private Ruta cargarDatosActuales(Ruta ruta) {
    ruta.setEntregas(ruta.getEntregaIds().stream()
            .map(id -> entregaRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("No existe la entrega " + id)))
            .toList());
    if (ruta.getCamionAsignado() != null) {
      Camion camion = camionRepository.findById(ruta.getCamionAsignado().getId())
              .orElseThrow(() -> new ResourceNotFoundException("No existe el camión de la ruta"));
      ruta.setCamionAsignado(camion);
    }
    return ruta;
  }

  private Ruta getRutaOrThrow(String id) {
    return rutaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No existe la ruta " + id));
  }

  private void validateInicioRuta(IniciarRutaDTO dto) {
    if (dto == null) {
      throw new BusinessException("El body de la donación es obligatorio");
    }
  }

  @Async
  public void procesarEventoAsincrono(String rawBody) {
    try {
      RespuestaRutaDTO evento = objectMapper.readValue(rawBody, RespuestaRutaDTO.class);
      if (evento.request_id() == null || evento.event_type() == null) {
        throw new IllegalArgumentException("El callback no tiene request_id o event_type");
      }
      if (resultadoPlanificacionService.procesar(evento)) {
        return;
      }

      if ("routing.completed".equals(evento.event_type())) {
        guardarRutas(evento.data());
      }
    } catch (Exception e) {
      log.error("Error al procesar el evento asíncrono de rutas: {}", e.getMessage(), e);
    }
  }

  public boolean esFirmaValida(String rawBody, String headerSignature) {
    try {
      String algorithm = "HmacSHA256";
      SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm);
      Mac sha256_HMAC = Mac.getInstance(algorithm);
      sha256_HMAC.init(secretKey);

      byte[] hash = sha256_HMAC.doFinal(rawBody.trim().getBytes(StandardCharsets.UTF_8));
      String expectedSignature = "sha256=" + HexFormat.of().formatHex(hash);

      return MessageDigest.isEqual(expectedSignature.getBytes(StandardCharsets.UTF_8),
              headerSignature.getBytes(StandardCharsets.UTF_8));
    } catch (Exception e) {
      return false;
    }
  }

  public void guardarRutas(PlanningResultDto data) {
    System.out.println("Entrando a guardarRutas. Rutas recibidas: " + (data.routes() != null ? data.routes().size() : "null"));

    if (data.routes() == null || data.routes().isEmpty()) {
      System.out.println("No hay rutas para procesar.");
      return;
    }

    List<Entrega> todasLasEntregas = entregaRepository.findAll();
    System.out.println("Total de entregas en la colección de Mongo: " + todasLasEntregas.size());

    for (RouteResultDto rutaDTO : data.routes()) {
      System.out.println("Procesando camión: " + rutaDTO.truckId());

      try {
        Camion camion = camionRepository.findByCodigo(rutaDTO.truckId())
                .orElseThrow(() -> new RuntimeException("Camion no encontrado: " + rutaDTO.truckId()));

        Ruta ruta = new Ruta(camion);

        if (rutaDTO.stops() != null && !rutaDTO.stops().isEmpty()) {
          for (var stopDto : rutaDTO.stops()) {
            if (stopDto != null && stopDto.deliveryCode() != null) {
              String entregaIdBuscado = stopDto.deliveryCode().replace("DEL-", "").trim();
              System.out.println("-> Buscando entrega en Mongo con ID limpio: [" + entregaIdBuscado + "]");

              Entrega entrega = todasLasEntregas.stream()
                      .filter(e -> {
                        if (e.getId() == null) return false;
                        String dbId = e.getId().toString().trim();
                        System.out.println("   -> Comparando DB ID: [" + dbId + "] con Buscado: [" + entregaIdBuscado + "]");
                        return dbId.equalsIgnoreCase(entregaIdBuscado);
                      })
                      .findFirst()
                      .orElse(null);

              if (entrega != null) {
                System.out.println("¡Entrega encontrada con éxito! Asignando a camión...");
                entrega.setCamionResponsable(camion);
                entregaRepository.save(entrega);

                ruta.getEntregas().add(entrega);
              } else {
                System.out.println("No se encontró ninguna entrega con el ID: " + entregaIdBuscado);
              }
            }
          }
        }
        rutaRepository.save(ruta);

        System.out.println("Ruta guardada exitosamente para camión: " + camion.getPatente());
      } catch (Exception e) {
        log.error("Error al guardar la ruta: {}", e.getMessage(), e);
      }
    }
  }
}