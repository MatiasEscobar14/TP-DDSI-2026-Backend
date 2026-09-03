package ar.edu.utn.frba.ddsi.incentivos.services.incentivos;

import ar.edu.utn.frba.ddsi.incentivos.client.donaciones.IDonacionesClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.RegistroDonacionEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.EventoProcesado;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoEventoProcesado;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.IEventosProcesadosRepository;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationEventPublisher;
import java.util.stream.Collectors;

@Service
public class IncentivosService implements IIncentivosService {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(IncentivosService.class);
    private final IDonanteRepository donanteRepository;
    private final IDonacionesRepository donacionesRepository;
    private final ICategoriasRepository categoriasRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final IEventosProcesadosRepository eventosProcesadosRepository;
    private final IDonacionesClient donacionesClient;

    public IncentivosService(IDonanteRepository donanteRepository,
                             IDonacionesRepository donacionesRepository,
                             ICategoriasRepository categoriasRepository,
                             ApplicationEventPublisher eventPublisher,
                             IEventosProcesadosRepository eventosProcesadosRepository, IDonacionesClient donacionesClient) {
        this.donanteRepository = donanteRepository;
        this.donacionesRepository = donacionesRepository;
        this.categoriasRepository = categoriasRepository;
        this.eventPublisher = eventPublisher;
        this.eventosProcesadosRepository = eventosProcesadosRepository;
        this.donacionesClient = donacionesClient;
    }

    @Override
    public MetricasResponse obtenerMetricas(long id) {
        Donante donante = donanteRepository.getDonanteById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        List<Donacion> donaciones = donante.getDonaciones();
        LocalDate hoy = LocalDate.now();

        int totalHistorico = donaciones.size();

        int donacionesMesActual = (int) donaciones.stream()
                .filter(d -> d.getFechaDeDonacion().getMonth() == hoy.getMonth()
                        && d.getFechaDeDonacion().getYear() == hoy.getYear())
                .count();

        int donacionesMesAnterior = (int) donaciones.stream()
                .filter(d -> d.getFechaDeDonacion().getMonth() == hoy.minusMonths(1).getMonth()
                        && d.getFechaDeDonacion().getYear() == hoy.minusMonths(1).getYear())
                .count();

        Map<String, Integer> donacionesPorMes = donaciones.stream()
                .collect(Collectors.groupingBy(
                        d -> d.getFechaDeDonacion().getYear() + "-" + d.getFechaDeDonacion().getMonthValue(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        int misionesCompletadas = donante.getMisionesCompletadas().size();

        return new MetricasResponse(
                totalHistorico,
                donacionesMesActual,
                donacionesMesAnterior,
                donacionesPorMes,
                misionesCompletadas
        );
    }

    @Override
    public List<MisionesResponse> obtenerMisiones(long id) {
        Donante donante = donanteRepository.getDonanteById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        return donante.getMisionesCompletadas().stream()
                .map(mision -> new MisionesResponse(
                        mision.getNombre(),
                        mision.getCantidadNecesaria(),
                        mision.getFechaDeCompletada()
                )).toList();
    }



    @Override
    public List<InsigniasResponse> obtenerInsignias(long id) {
        Donante donante = donanteRepository.getDonanteById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        return donante.getInsignias().stream()
                .map(insignia -> new InsigniasResponse(
                        insignia.getNombre(),
                        insignia.getFechaOtorgamiento(),
                        insignia.getDescripcion()
                )).toList();
    }

    @Override
    public void registrarDonacion(RegistroDonacionEvent event) {

        if(eventosProcesadosRepository.existsByEventId(event.eventId())){
            log.info(
                    "Evento ya procesado. Ignorando: eventId={}",
                    event.eventId()
            );
            return;
        }

        RegistroDonacionInputDTO dto = donacionesClient.obtenerRegistroDonacionPorId(event.registroDonacionId());

        //Procesar

        eventosProcesadosRepository.save(
                new EventoProcesado(
                        event.eventId(),
                        LocalDateTime.now(),
                        TipoEventoProcesado.REGISTRO_DONACION_CREADA
                )
        );

        /*Donante donante = donanteRepository.getDonanteById(donacionRequest.getDonanteId())
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        List<Categoria> categorias = donacionRequest.getCategorias()
                .stream()
                .map(categoriaDTO -> new Categoria(categoriaDTO.getId(), categoriaDTO.getNombre()))
                .toList();

        Donacion donacion = new Donacion(
                donacionRequest.getDonacionId(),
                donante,
                donacionRequest.getFechaDeDonacion(),
                donacionRequest.getCantidadDeBienes(),
                donacionRequest.getEntregadaExitosamente()
        );

        donacion.agregarCategorias(categorias);

        donante.agregarDonacion(donacion);
        donante.getEstadoCategoria().procesarDonacion(donante, donacion);

        donacionesRepository.guardarDonacion(donacion);
        donanteRepository.guardarDonante(donante);

        donante.obtenerYLimpiarEventos().forEach(eventPublisher::publishEvent);*/
    }

    @Override
    public DonanteResponse obtenerDonantePorId(long id) {
        Donante donante = donanteRepository.getDonanteById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        return new DonanteResponse(
                donante.getId(),
                donante.getEstadoCategoria()
        );
    }
}
