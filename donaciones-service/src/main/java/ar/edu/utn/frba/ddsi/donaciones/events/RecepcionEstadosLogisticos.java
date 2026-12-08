package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.CambioEstadoDonacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.ICambioLogisticoPendienteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IDonacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import tools.jackson.databind.ObjectMapper;

/** Conserva eventos anticipados sin bloquear la cola delante de sus predecesores. */
@Component @RequiredArgsConstructor @Slf4j
public class RecepcionEstadosLogisticos {
    private final ICambioLogisticoPendienteRepository pendientes;
    private final IDonacionService donaciones;
    private final ObjectMapper json;
    public void recibir(CambioEstadoDonacionEvent evento) {
        if (evento.eventId() == null || evento.donacionId() == null || evento.estadoDonacion() == null)
            throw new IllegalArgumentException("Cambio de estado incompleto");
        pendientes.saveAndFlush(new CambioLogisticoPendiente(evento.eventId(), json.writeValueAsString(evento)));
        aplicar(evento);
    }
    @Scheduled(fixedDelayString = "${donaciones.estados.reintento-ms:5000}")
    public void reintentar() {
        for (var pendiente : pendientes.findAll()) aplicar(json.readValue(pendiente.getPayload(), CambioEstadoDonacionEvent.class));
    }
    private void aplicar(CambioEstadoDonacionEvent evento) {
        try {
            donaciones.nuevoEstado(evento);
            pendientes.deleteById(evento.eventId());
        } catch (RuntimeException ex) {
            log.debug("Estado logístico pendiente de predecesor o recuperación: {}", evento.eventId(), ex);
        }
    }
}
