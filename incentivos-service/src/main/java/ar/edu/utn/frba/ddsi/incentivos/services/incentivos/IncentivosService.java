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
import java.time.LocalDate;
import java.util.Comparator;
import ar.edu.utn.frba.ddsi.incentivos.repositories.misiones.IMisionesRepository;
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
    private final IMisionesRepository misionesRepository;
    private final ar.edu.utn.frba.ddsi.incentivos.services.analitica.RankingService rankings;

    public IncentivosService(IDonanteRepository donanteRepository,
                             IRegistroDonacionesRepository registroDonacionesRepository,
                             ISubcategoriasRepository subcategoriasRepository,
                             ApplicationEventPublisher eventPublisher,
                             IEventosProcesadosRepository eventosProcesadosRepository,
                             IDonacionesClient donacionesClient,
                             RegistroDonacionMapper registroDonacionMapper,
                             TransactionTemplate transactionTemplate, IDonacionesRepository donacionesRepository,
                             IMisionesRepository misionesRepository,
                             ar.edu.utn.frba.ddsi.incentivos.services.analitica.RankingService rankings) {
        this.donanteRepository = donanteRepository;
        this.registroDonacionesRepository = registroDonacionesRepository;
        this.subcategoriasRepository = subcategoriasRepository;
        this.eventPublisher = eventPublisher;
        this.eventosProcesadosRepository = eventosProcesadosRepository;
        this.donacionesClient = donacionesClient;
        this.registroDonacionMapper = registroDonacionMapper;
        this.transactionTemplate = transactionTemplate;
        this.donacionesRepository = donacionesRepository;
        this.misionesRepository = misionesRepository;
        this.rankings = rankings;
    }

    @Override
    @Transactional(readOnly = true)
    @org.springframework.security.access.prepost.PreAuthorize(
            "hasAnyRole('DONANTE_HUMANO', 'DONANTE_JURIDICO') and @accesoEstadisticas.esTitular(#id, authentication)")
    public MetricasResponse obtenerMetricas(long id) {
        Donante donante = donanteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donante no encontrado"));
        var rankingActual = rankings.calcularActual();
        var estadisticas = ar.edu.utn.frba.ddsi.incentivos.models.analitica.EstadisticasDonante.calcular(donante, rankingActual.getPeriodo());
        return MetricasResponse.de(estadisticas, rankingActual.posicionDe(id));
    }

    @Transactional
    @Override
    public List<MisionesResponse> obtenerMisiones(long donanteId) {
        Donante donante = donanteRepository.findByIdForUpdate(donanteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Donante no encontrado: " + donanteId));

        donante.inicializarMisiones(misionesRepository.findAll());
        donante.actualizarVigencia(LocalDate.now());
        ProgresoMision actual = donante.obtenerProgresoMisionActual();

        return donante.getProgresosMisiones().stream()
                .sorted(Comparator.comparing((ProgresoMision p) ->
                        p.getMision().getCategoriaDonante() == null ? "Colaborador" : p.getMision().getCategoriaDonante())
                        .thenComparingInt(p -> p.getMision().getOrden()))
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
                progreso.getFechaCompletada(),
                progreso.getObjetivo(),
                progreso.getProgresoRestante(),
                estado == EstadoMision.EN_CURSO,
                estado == EstadoMision.DISPONIBLE,
                progreso.getDonante().getProgresoCategoria().getNombreCategoria(),
                mision.getCategoriaDonante() == null ? "Colaborador" : mision.getCategoriaDonante(),
                progreso.getInsignia() == null ? null : toDTO(progreso.getInsignia())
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
        if (event == null || event.eventId() == null || event.estadoDonacion() == null) throw new IllegalArgumentException("Evento incompleto");
        // La cola conserva el binding anterior, pero Logística ya no modifica esta proyección directamente.
        if ("LOGISTICA".equals(event.origen()) || (event.donacionId() != null && !"DONACIONES".equals(event.origen()))) return;
        if (eventosProcesadosRepository.existsByEventId(event.eventId())) return;
        if (event.registroDonacionId() == null) throw new IllegalArgumentException("Falta registroDonacionId");
        RegistroDonacionInputDTO dto = donacionesClient.obtenerRegistroDonacionPorId(event.registroDonacionId());
        if (dto == null || !event.registroDonacionId().equals(dto.id()) || dto.donanteId() == null)
            throw new IllegalStateException("Respuesta inconsistente de Donaciones");
        try {
            transactionTemplate.executeWithoutResult(status -> {
                Donante donante = donanteRepository.findByIdForUpdate(dto.donanteId())
                        .orElseThrow(() -> new IllegalStateException("Donante no precargado: " + dto.donanteId()));
                if (eventosProcesadosRepository.existsByEventId(event.eventId())) return;
                List<Mision> catalogo = misionesRepository.findAll();
                donante.inicializarMisiones(catalogo);
                donante.actualizarVigencia(LocalDate.now());
                asegurarRegistro(dto, donante);
                donante.inicializarMisiones(catalogo);
                if (event.donacionId() != null) {
                    if (dto.donaciones() == null || dto.donaciones().stream()
                            .filter(Objects::nonNull).noneMatch(d -> event.donacionId().equals(d.id())))
                        throw new IllegalArgumentException("Donación ajena al registro");
                    Donacion donacion = donacionesRepository.findById(event.donacionId()).orElseThrow();
                    if (donacion.aplicarEstadoConfirmado(event.estadoDonacion(), event.secuencia(), event.entidadBeneficiariaId(), event.fechaEntrega()))
                        donante.procesarDonacionEntregada(donacion);
                    donacionesRepository.save(donacion);
                }
                donante.inicializarMisiones(catalogo);
                // findByIdForUpdate devuelve el agregado gestionado. Un merge aquí copia la
                // insignia nueva y deja al evento apuntando a la instancia transitoria original.
                // El flush persiste por cascade las mismas instancias antes de guardar el outbox.
                donanteRepository.flush();
                eventosProcesadosRepository.saveAndFlush(new EventoProcesado(event.eventId(), LocalDateTime.now(),
                        "ENTREGADA".equals(event.estadoDonacion()) ? TipoEventoProcesado.DONACION_ENTREGADA_EXITOSAMENTE
                                : TipoEventoProcesado.REGISTRO_DONACION_CREADA));
                donante.obtenerYLimpiarEventos().forEach(eventPublisher::publishEvent);
            });
        } catch (DataIntegrityViolationException ex) {
            if (!eventosProcesadosRepository.existsByEventId(event.eventId())) throw ex;
        }
    }

    private void asegurarRegistro(RegistroDonacionInputDTO dto, Donante donante) {
        // Idempotencia de negocio: otro eventId para el mismo registro tampoco vuelve a procesar las misiones.
        if (registroDonacionesRepository.existsById(dto.id())) return;
        if (dto.donaciones() == null || dto.donaciones().isEmpty()) throw new IllegalArgumentException("Registro sin donaciones");
        if (dto.donaciones().stream().anyMatch(d -> d == null || d.id() == null
                || d.subcategoriaId() == null || d.fechaCreacion() == null || d.bienes() == null
                || d.bienes().stream().anyMatch(b -> b == null || b.id() == null
                    || b.cantidad() == null || b.cantidad() <= 0)))
            throw new IllegalArgumentException("Registro con donaciones o cantidades incompletas");
        RegistroDonacion registro = registroDonacionMapper.toDomain(dto);
        registro.setDonante(donante);
        Set<Long> ids = dto.donaciones().stream().map(DonacionInputDTO::subcategoriaId).collect(Collectors.toSet());
        Map<Long, Subcategoria> subcategorias = subcategoriasRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Subcategoria::getId, Function.identity()));
        for (int i = 0; i < dto.donaciones().size(); i++) {
            Donacion donacion = registro.getDonaciones().get(i);
            if (donacionesRepository.existsById(donacion.getId())) throw new IllegalStateException("Donación ya registrada bajo otro registro");
            Subcategoria sub = subcategorias.get(dto.donaciones().get(i).subcategoriaId());
            if (sub == null) throw new IllegalStateException("Subcategoría no precargada");
            donacion.setDonante(donante); donacion.setSubcategoria(sub);
            donacion.setEstado("EN_DEPOSITO"); donacion.setVersionEstado(1L);
        }
        registroDonacionesRepository.saveAndFlush(registro);
        donante.procesarRegistroDonacion(registro);
    }


    @Override
    public DonanteResponse obtenerDonantePorId(long id) {
        Donante donante = donanteRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donante no encontrado"));

        return new DonanteResponse(
                donante.getId(),
                donante.getProgresoCategoria()
        );
    }
}
