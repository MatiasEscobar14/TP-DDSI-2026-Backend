package ar.edu.utn.frba.ddsi.incentivos.services.incentivos;

import ar.edu.utn.frba.ddsi.incentivos.client.donaciones.IDonacionesClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.DonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.RegistroDonacionEvent;
import ar.edu.utn.frba.ddsi.incentivos.mappers.RegistroDonacionMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.*;
import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoEventoProcesado;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IRegistroDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.DonanteRepositoryInMemory;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.eventos.IEventosProcesadosRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.subcategorias.ISubcategoriasRepository;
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
    private final DonanteRepositoryInMemory donanteRepositoryInMemory;
    private final IDonanteRepository donanteRepository;
    private final IRegistroDonacionesRepository registroDonacionesRepository;
    private final ISubcategoriasRepository  subcategoriasRepository;
    private final ICategoriasRepository categoriasRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final IEventosProcesadosRepository eventosProcesadosRepository;
    private final IDonacionesClient donacionesClient;
    private final RegistroDonacionMapper registroDonacionMapper;

    public IncentivosService(DonanteRepositoryInMemory donanteRepositoryInMemory, IDonanteRepository donanteRepository,
                             IDonacionesRepository donacionesRepository, IRegistroDonacionesRepository registroDonacionesRepository, ISubcategoriasRepository subcategoriasRepository,
                             ICategoriasRepository categoriasRepository,
                             ApplicationEventPublisher eventPublisher,
                             IEventosProcesadosRepository eventosProcesadosRepository, IDonacionesClient donacionesClient, RegistroDonacionMapper registroDonacionMapper) {
        this.donanteRepositoryInMemory = donanteRepositoryInMemory;
        this.donanteRepository = donanteRepository;
        this.registroDonacionesRepository = registroDonacionesRepository;
        this.subcategoriasRepository = subcategoriasRepository;
        this.categoriasRepository = categoriasRepository;
        this.eventPublisher = eventPublisher;
        this.eventosProcesadosRepository = eventosProcesadosRepository;
        this.donacionesClient = donacionesClient;
        this.registroDonacionMapper = registroDonacionMapper;
    }

    @Override
    public MetricasResponse obtenerMetricas(long id) {
        Donante donante = donanteRepositoryInMemory.getDonanteById(id)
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
        );
    }

    @Override
    public List<MisionesResponse> obtenerMisiones(long id) {
        Donante donante = donanteRepositoryInMemory.getDonanteById(id)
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
        Donante donante = donanteRepository.findById(id)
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

        //GET a donaciones-service para obtener la estructura del registro de la donacion
        RegistroDonacionInputDTO dto = donacionesClient.obtenerRegistroDonacionPorId(event.registroDonacionId());

        //Mapping DTO -> Domain
        RegistroDonacion registro = registroDonacionMapper.toDomain(dto);

        //Obtenemos el donante por el ID recibido en el DTO
        Donante donante = donanteRepository
                .findById(dto.donanteId())
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        registro.setDonante(donante);

        //A cada donacion le asignamos la subcategoria
        for (int i = 0; i < dto.donaciones().size(); i++) {

            DonacionInputDTO donacionDTO = dto.donaciones().get(i);
            Donacion donacion = registro.getDonaciones().get(i);

            donacion.setDonante(donante);

            Subcategoria subcategoria = subcategoriasRepository
                    .findById(donacionDTO.subcategoriaId())
                    .orElseThrow();

            donacion.setSubcategoria(subcategoria);
        }

        //TODO:llamar a estado categoria para que procese la donacion

        //Guardamos el registro
        registroDonacionesRepository.save(registro);

        eventosProcesadosRepository.save(
                new EventoProcesado(
                        event.eventId(),
                        LocalDateTime.now(),
                        TipoEventoProcesado.REGISTRO_DONACION_CREADA
                )
        );

        /*Donante donante = donanteRepositoryInMemory.getDonanteById(donacionRequest.getDonanteId())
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
        donanteRepositoryInMemory.guardarDonante(donante);

        donante.obtenerYLimpiarEventos().forEach(eventPublisher::publishEvent);*/
    }

    @Override
    public DonanteResponse obtenerDonantePorId(long id) {
        Donante donante = donanteRepositoryInMemory.getDonanteById(id)
                .orElseThrow(() -> new RuntimeException("Donante no encontrado"));

        return new DonanteResponse(
                donante.getId(),
                donante.getEstadoCategoria()
        );
    }
}
