package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.client.IDonacionesClient;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.events.dto.RegistroDonacionEvent;
import ar.edu.utn.frba.ddsi.logistica.mappers.IDonacionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entites.EventoProcesado;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donante;
import ar.edu.utn.frba.ddsi.logistica.models.enums.TipoEventoProcesado;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IDonanteRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntidadesBeneficiariasRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEventoProcesadoRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.IDonacionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class DonacionService implements IDonacionService {

    private final IDonacionRepository donacionRepository;
    private final IEntidadesBeneficiariasRepository entidadesBeneficiariasRepository;
    private final IDonanteRepository donanteRepository;
    private final IEventoProcesadoRepository eventosProcesadosRepository;
    private final IDonacionesClient donacionesClient;
    private final IDonacionMapper donacionesMapper;

    public DonacionService(IDonacionRepository donacionRepository,
                           IEntidadesBeneficiariasRepository entidadesBeneficiariasRepository,
                           IDonanteRepository donanteRepository,
                           IEventoProcesadoRepository eventoProcesadoRepository,
                           IDonacionesClient donacionesClient, IDonacionMapper donacionesMapper) {
        this.donacionRepository = donacionRepository;
        this.entidadesBeneficiariasRepository = entidadesBeneficiariasRepository;
        this.donanteRepository = donanteRepository;
        this.eventosProcesadosRepository = eventoProcesadoRepository;
        this.donacionesClient = donacionesClient;
        this.donacionesMapper = donacionesMapper;
    }

    public void registrarDonacion(RegistroDonacionEvent event){
        log.info("Paso 1: iniciando registro. eventId={}, registroDonacionId={}",
                event.eventId(), event.registroDonacionId());

        if (eventosProcesadosRepository.existsByEventId(event.eventId())) {
            log.info("Paso 2: evento ya procesado. eventId={}", event.eventId());
            return;
        }

        log.info("Paso 3: consultando registro en Donaciones. id={}",
                event.registroDonacionId());

        RegistroDonacionInputDTO dto =
                donacionesClient.obtenerRegistroDonacionPorId(event.registroDonacionId());

        procesar(dto);
        marcarComoProcesado(event);
    }

    private void marcarComoProcesado(RegistroDonacionEvent event) {
        try {
            eventosProcesadosRepository.insert(
                    new EventoProcesado(event.eventId(), LocalDateTime.now(),
                            TipoEventoProcesado.REGISTRO_DONACION_CREADA));
        } catch (DuplicateKeyException e) {
            log.info("Evento procesado concurrentemente. eventId={}", event.eventId());
        }
    }

    private void procesar(RegistroDonacionInputDTO dto) {

        Donante donante = donanteRepository.findById(dto.donanteId())
                .orElseThrow(() -> new RuntimeException(
                        "Donante no encontrado: " + dto.donanteId()
                ));

        log.info("Donante encontrado: id={}", dto.donanteId());

        List<Donacion> donaciones = donacionesMapper.toDomain(dto, donante);

        donacionRepository.saveAll(donaciones);
    }
}