package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDomainEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.procesoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.INecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IResultadoMatchmakingRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IMatchmakingService;
import ar.edu.utn.frba.ddsi.donaciones.validators.EstadoDonacionValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

@Transactional
@Service
@RequiredArgsConstructor
public class MatchmakingService implements IMatchmakingService {

    private final procesoMatchmaking matchmaking;
    private final IDonacionRepository donacionRepository; // Uso de la interfaz
    private final IEntidadBeneficiariaRepository entidadRepository;   // Uso de la interfaz
    private final IResultadoMatchmakingRepository resultadoMatchmakingRepository;
    private final INecesidadRepository necesidadRepository;
    private final IDonacionMapper donacionMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Scheduled(cron = "0 0 0 * * ?") // 12 de la noche diaria
    public void ejecutarMatchmakingDiario() {
        System.out.println("Cron activado (00:00 AM) - Ejecutando proceso diario...");

        List<EntidadBeneficiaria> entidades = entidadRepository.findAll();
        List<Donacion> donaciones = buscarDonacionesEnDeposito();

        if (donaciones.isEmpty()) return;

        for (Donacion d : donaciones) {
            List<Necesidad> necesidadesResultado = matchmaking.procesarDonacion(d, entidades);
            ResultadoMatchmaking resultadoActual = new ResultadoMatchmaking(d.getId(), necesidadesResultado);

            resultadoMatchmakingRepository.save(resultadoActual);
        }
    }

    public ResultadoMatchmaking obtenerMatchmakingParaDonacion(Long idDonacion) {
        // Buscamos usando el método correcto que filtra por el ID de la donación interna
        return resultadoMatchmakingRepository.findFirstByIdDonacionOrderByIdDesc(idDonacion)
                .orElseThrow(() -> new ResourceNotFoundException("El algoritmo aún no ha procesado la donación con ID: " + idDonacion));
    }

    // Último resultado de cada donación en una sola consulta (mismo criterio que obtenerMatchmakingParaDonacion).
    // Las donaciones que todavía no se procesaron no aparecen en la lista.
    @Override
    @Transactional(readOnly = true)
    public List<ResultadoMatchmaking> obtenerResultadosParaDonaciones(List<Long> idsDonacion) {
        if (idsDonacion == null || idsDonacion.isEmpty()) {
            return List.of();
        }
        return resultadoMatchmakingRepository.findByIdDonacionIn(idsDonacion).stream()
                .collect(Collectors.toMap(ResultadoMatchmaking::getIdDonacion, Function.identity(),
                        BinaryOperator.maxBy(Comparator.comparing(ResultadoMatchmaking::getId))))
                .values().stream()
                .sorted(Comparator.comparing(ResultadoMatchmaking::getIdDonacion))
                .toList();
    }
    private List<Donacion> buscarDonacionesEnDeposito(){
        return donacionRepository.findAll()
                .stream()
                .filter(d -> d.getEstado() == EstadoDonacion.EN_DEPOSITO)
                .toList();
    }

    public ResultadoMatchmaking procesarADemanda(Long idDonacion){
        Donacion donacion = donacionRepository.findByIdForUpdate(idDonacion)
                .orElseThrow(()-> new ResourceNotFoundException("No se encontro la donacion con ID:" + idDonacion));

        List<EntidadBeneficiaria>entidades = entidadRepository.findAll();
        List <Necesidad> necesidadesResultado = matchmaking.procesarDonacion(donacion,entidades);

        ResultadoMatchmaking resultadoActual = new ResultadoMatchmaking(donacion.getId(),necesidadesResultado);

        return resultadoMatchmakingRepository.save(resultadoActual);
    }

    @Override
    public DonacionDTO confirmarAsignacion(Long idDonacion, Long idNecesidad, String usuarioResponsable) {
        LocalDateTime fechaOperacion = LocalDateTime.now();

        Donacion donacion = donacionRepository.findByIdForUpdate(idDonacion)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la donacion con ID:" + idDonacion));

        Necesidad necesidad = necesidadRepository.findById(idNecesidad)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la necesidad con ID:" + idNecesidad));

        if (donacion.getEstado() != EstadoDonacion.EN_DEPOSITO) {
            throw new BusinessException("La donacion no esta disponible para asignar (estado actual: " + donacion.getEstado() + ")");
        }

        if (Boolean.TRUE.equals(necesidad.getCompletada())) {
            throw new BusinessException("La necesidad seleccionada ya fue satisfecha");
        }

        if (!necesidad.getSubCategoria().getNombre().equalsIgnoreCase(donacion.getSubCategoria().getNombre())) {
            throw new BusinessException("La necesidad seleccionada no corresponde a la subcategoria de la donacion");
        }

        EntidadBeneficiaria entidad = necesidad.getEntidadBeneficiaria();

        EstadoDonacion estadoAnterior = donacion.getEstado();

        if (!EstadoDonacionValidator.esTransicionValida(estadoAnterior, EstadoDonacion.ASIGNACION_REALIZADA)) {
            throw new BusinessException("No es posible pasar de " + estadoAnterior + " a " + EstadoDonacion.ASIGNACION_REALIZADA);
        }

        donacion.asignar(entidad);
        registrarHistorialEstado(donacion, estadoAnterior, EstadoDonacion.ASIGNACION_REALIZADA, usuarioResponsable, fechaOperacion);
        donacion.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        donacion.setFechaUltimaModificacion(fechaOperacion);

        int cantidadDonada = donacion.getBienes().stream().mapToInt(Bien::getCantidad).sum();
        necesidad.registrarCantidadSatisfecha(cantidadDonada);

        donacionRepository.save(donacion);
        applicationEventPublisher.publishEvent(new ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent(
                java.util.UUID.randomUUID(), null, donacion.getId(), donacion.getEstado()));
        necesidadRepository.save(necesidad);

        applicationEventPublisher.publishEvent(new DonacionAsignadaDomainEvent(donacion, entidad));

        return donacionMapper.toDTO(donacion);
    }

    private void registrarHistorialEstado(Donacion donacion, EstadoDonacion estadoAnterior, EstadoDonacion estadoNuevo, String usuarioResponsable, LocalDateTime fechaOperacion) {
        HistorialEstadoDonacion historial = new HistorialEstadoDonacion();

        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo);
        historial.setFechaCambio(fechaOperacion);
        historial.setObservacion("Asignacion confirmada por administrador a partir del resultado de matchmaking");
        historial.setUsuarioResponsable(usuarioResponsable);

        donacion.getHistorialEstados().add(historial);
    }

}