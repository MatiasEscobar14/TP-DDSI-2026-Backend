package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.insignias.InsigniasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.metricas.MetricasResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.misiones.MisionesResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.repositories.categorias.ICategoriasRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donaciones.IDonacionesRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import java.util.stream.Collectors;

@Service
public class IncentivosService implements IIncentivosService {
    private final IDonanteRepository donanteRepository;
    private final IDonacionesRepository donacionesRepository;
    private final ICategoriasRepository categoriasRepository;
    private final ApplicationEventPublisher eventPublisher;

    public IncentivosService(IDonanteRepository donanteRepository,
                             IDonacionesRepository donacionesRepository,
                             ICategoriasRepository categoriasRepository,
                             ApplicationEventPublisher eventPublisher) {
        this.donanteRepository = donanteRepository;
        this.donacionesRepository = donacionesRepository;
        this.categoriasRepository = categoriasRepository;
        this.eventPublisher = eventPublisher;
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
    public void registrarDonacion(DonacionRequest donacionRequest) {
        Donante donante = donanteRepository.getDonanteById(donacionRequest.getDonanteId())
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

        donante.obtenerYLimpiarEventos().forEach(eventPublisher::publishEvent);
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
