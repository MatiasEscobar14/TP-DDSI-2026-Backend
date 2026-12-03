package ar.edu.utn.frba.ddsi.incentivos.services.incentivos;

import ar.edu.utn.frba.ddsi.incentivos.client.donaciones.IDonacionesClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.DonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.EstadoMision;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.incentivos.mappers.RegistroDonacionMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso.ProgresoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoEventoProcesado;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.IEventosProcesadosRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.subcategorias.ISubcategoriasRepository;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class IncentivosService implements IIncentivosService {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(IncentivosService.class);
    private final IDonanteRepository donanteRepository;
    private final IRegistroDonacionesRepository registroDonacionesRepository;
    private final ISubcategoriasRepository  subcategoriasRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final IEventosProcesadosRepository eventosProcesadosRepository;
    private final IDonacionesClient donacionesClient;
    private final RegistroDonacionMapper registroDonacionMapper;
    private final TransactionTemplate transactionTemplate;
    private final IDonacionesRepository donacionesRepository;

    public IncentivosService(IDonanteRepository donanteRepository,
                             IRegistroDonacionesRepository registroDonacionesRepository,
                             ISubcategoriasRepository subcategoriasRepository,
                             ApplicationEventPublisher eventPublisher,
                             IEventosProcesadosRepository eventosProcesadosRepository,
                             IDonacionesClient donacionesClient,
                             RegistroDonacionMapper registroDonacionMapper,
                             TransactionTemplate transactionTemplate, IDonacionesRepository donacionesRepository) {
        this.donanteRepository = donanteRepository;
        this.registroDonacionesRepository = registroDonacionesRepository;
        this.subcategoriasRepository = subcategoriasRepository;
        this.eventPublisher = eventPublisher;
        this.eventosProcesadosRepository = eventosProcesadosRepository;
        this.donacionesClient = donacionesClient;
        this.registroDonacionMapper = registroDonacionMapper;
        this.transactionTemplate = transactionTemplate;
        this.donacionesRepository = donacionesRepository;
    }

    @Override
    public MetricasResponse obtenerMetricas(long id) {
        /*Donante donante = donanteRepositoryInMemory.getDonanteById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        List<Donacion> donaciones = donante.getDonaciones();
        LocalDate hoy = LocalDate.now();

        int totalHistorico = donaciones.size();

        int donacionesMesActual = (int) donaciones.stream()
                .filter(d -> d.getFechaCreacion().getMonth() == hoy.getMonth()
                        && d.getFechaCreacion().getYear() == hoy.getYear())
                .count();

        int donacionesMesAnterior = (int) donaciones.stream()
                .filter(d -> d.getFechaCreacion().getMonth() == hoy.minusMonths(1).getMonth()
                        && d.getFechaCreacion().getYear() == hoy.minusMonths(1).getYear())
                .count();

        Map<String, Integer> donacionesPorMes = donaciones.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getFechaCreacion().getYear() + "-" + d.getFechaCreacion().getMonthValue(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        int misionesCompletadas = donante.getMisionesCompletadas().size();

        return new MetricasResponse(
                totalHistorico,
                donacionesMesActual,
                donacionesMesAnterior,
                donacionesPorMes,
                misionesCompletadas
        );*/
        return null;
    }

    @Transactional(readOnly = true)
    @Override
    public List<MisionesResponse> obtenerMisiones(long donanteId) {
        Donante donante = donanteRepository.findById(donanteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Donante no encontrado: " + donanteId));

        ProgresoMision actual = donante.obtenerProgresoMisionActual();

        return donante.getProgresosMisiones().stream()
                .map(progreso -> toDTO(progreso, estadoDe(progreso, actual)))
                .toList();
    }

    private EstadoMision estadoDe(ProgresoMision progreso, ProgresoMision actual) {
        if (progreso.isCompletada()) {
            return EstadoMision.COMPLETADA;
        }
        if (progreso == actual) {
            return EstadoMision.EN_CURSO;
        }
        return EstadoMision.DISPONIBLE;
    }

    private MisionesResponse toDTO(ProgresoMision progreso, EstadoMision estado) {
        Mision mision = progreso.getMision();
        return new MisionesResponse(
                mision.getId(),
                mision.getNombre(),
                estado,
                progreso.getProgresoActual(),
                progreso.getFechaInicio(),
                progreso.getFechaCompletada()
        );
    }

    @Transactional(readOnly = true)
    @Override
    public List<InsigniasResponse> obtenerInsignias(long donanteId) {
        Donante donante = donanteRepository.findById(donanteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Donante no encontrado: " + donanteId));

        return donante.getProgresosMisiones().stream()
                .map(ProgresoMision::getInsignia)
                .filter(Objects::nonNull)
                .map(this::toDTO)
                .toList();
    }

    private InsigniasResponse toDTO(Insignia insignia) {
        return new InsigniasResponse(
                insignia.getNombre(),
                insignia.getDescripcion(),
                insignia.getFechaOtorgamiento()
        );
    }

    public void registrarCambioEstadoDonacion(CambioEstadoDonacionEvent event) {

        switch (event.estadoDonacion()) {

            case "EN_DEPOSITO" -> {
                // Donaciones informa el alta del registro. Logística informa el regreso de una donación.
                if (event.registroDonacionId() != null) {
                    registrarDonacion(event);
                } else {
                    ignorarEvento(event);
                }
            }

            case "ENTREGADA" ->
                    registrarEntrega(event);

            default ->
                    ignorarEvento(event);
        }
    }

    private void ignorarEvento(CambioEstadoDonacionEvent event) {

        if (eventosProcesadosRepository.existsByEventId(event.eventId())) {
            log.info("Evento ya procesado. eventId={}", event.eventId());
            return;
        }

        eventosProcesadosRepository.save(
                new EventoProcesado(
                        event.eventId(),
                        LocalDateTime.now(),
                        TipoEventoProcesado.CAMBIO_ESTADO_DONACION_IGNORADO
                )
        );

        log.info(
                "Evento ignorado por Incentivos: estado={}, eventId={}",
                event.estadoDonacion(),
                event.eventId()
        );
    }

    private void registrarEntrega(CambioEstadoDonacionEvent event) {

        if (eventosProcesadosRepository.existsByEventId(event.eventId())) {
            log.info("Evento ya procesado. eventId={}", event.eventId());
            return;
        }

        transactionTemplate.executeWithoutResult(status -> {

            eventosProcesadosRepository.saveAndFlush(
                    new EventoProcesado(
                            event.eventId(),
                            LocalDateTime.now(),
                            TipoEventoProcesado.DONACION_ENTREGADA_EXITOSAMENTE
                    )
            );

            Donacion donacion = donacionesRepository
                    .findById(event.donacionId())
                    .orElseThrow(() -> new RuntimeException(
                            "Donación no encontrada: " + event.donacionId()
                    ));

            donacion.setEntregadaExitosamente(true);

            donacionesRepository.save(donacion);

            Donante donante = donacion.getDonante();

            donante.procesarDonacionEntregada(donacion);

            donante.obtenerYLimpiarEventos()
                    .forEach(eventPublisher::publishEvent);
        });

        log.info(
                "Donación entregada correctamente. donacionId={}",
                event.donacionId()
        );
    }

    private void registrarDonacion(CambioEstadoDonacionEvent event) {

        if (eventosProcesadosRepository.existsByEventId(event.eventId())) {
            log.info("flujo=incentivos_donacion resultado=duplicado eventId={} registroDonacionId={}",
                    event.eventId(), event.registroDonacionId());
            return;
        }

        log.debug("flujo=incentivos_donacion paso=consulta_registro eventId={} registroDonacionId={}",
                event.eventId(), event.registroDonacionId());

        RegistroDonacionInputDTO dto =
                donacionesClient.obtenerRegistroDonacionPorId(event.registroDonacionId());

        log.debug("flujo=incentivos_donacion paso=registro_obtenido eventId={} cantidadDonaciones={}",
                event.eventId(), dto.donaciones().size());

        try {
            transactionTemplate.executeWithoutResult(status -> procesar(event, dto));
            // executeWithoutResult retorna despues de confirmar la transaccion.
            log.info("flujo=incentivos_donacion resultado=procesado eventId={} registroDonacionId={} donanteId={} cantidadDonaciones={}",
                    event.eventId(), event.registroDonacionId(), dto.donanteId(), dto.donaciones().size());
        } catch (DataIntegrityViolationException e) {
            if (!eventosProcesadosRepository.existsByEventId(event.eventId())) {
                throw e;
            }
            log.info("flujo=incentivos_donacion resultado=duplicado_concurrente eventId={} registroDonacionId={}",
                    event.eventId(), event.registroDonacionId());
        }
    }

    private void procesar(CambioEstadoDonacionEvent event, RegistroDonacionInputDTO dto) {
        eventosProcesadosRepository.saveAndFlush(
                new EventoProcesado(event.eventId(), LocalDateTime.now(),
                        TipoEventoProcesado.REGISTRO_DONACION_CREADA));

        log.debug("Procesando evento: {}", event.eventId());

        Donante donante = donanteRepository.findById(dto.donanteId())
                .orElseThrow(() -> new RuntimeException(
                        "Donante no encontrado: " + dto.donanteId()
                ));

        log.debug("Donante encontrado: id={}", dto.donanteId());

        RegistroDonacion registro = registroDonacionMapper.toDomain(dto);
        registro.setDonante(donante);

        if (dto.donaciones().size() != registro.getDonaciones().size()) {
            throw new IllegalStateException("Mapeo inconsistente en registro " + event.registroDonacionId());
        }

        Set<Long> ids = dto.donaciones().stream()
                .map(DonacionInputDTO::subcategoriaId)
                .collect(Collectors.toSet());
        Map<Long, Subcategoria> subcategorias = subcategoriasRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Subcategoria::getId, Function.identity()));

        log.debug("IDs de subcategorías solicitados: {}", ids);
        log.debug("IDs de subcategorías encontrados: {}", subcategorias.keySet());

        for (int i = 0; i < dto.donaciones().size(); i++) {
            Long subId = dto.donaciones().get(i).subcategoriaId();
            Subcategoria sub = subcategorias.get(subId);
            if (sub == null) {
                throw new RuntimeException("Subcategoria no encontradoa");
            }
            Donacion donacion = registro.getDonaciones().get(i);
            donacion.setDonante(donante);
            donacion.setSubcategoria(sub);
        }

        log.debug("Guardando registro de donación...");
        registroDonacionesRepository.save(registro);

        log.debug("Procesando reglas y progreso del donante...");
        donante.procesarRegistroDonacion(registro);

        log.debug("Publicando eventos de dominio...");
        donante.obtenerYLimpiarEventos().forEach(eventPublisher::publishEvent);
    }


    @Override
    public DonanteResponse obtenerDonantePorId(long id) {
        Donante donante = donanteRepository
                .findById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        return new DonanteResponse(
                donante.getId(),
                donante.getProgresoCategoria()
        );
    }
}
