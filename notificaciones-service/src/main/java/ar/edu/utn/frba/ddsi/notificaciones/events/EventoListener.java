package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.services.IEventoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EventoListener {

    private final IEventoService eventoService;

    public EventoListener(IEventoService eventoService) {
        this.eventoService = eventoService;
    }

    @RabbitListener(queues = "${notificaciones.queues.inactividad-donante}")
    public void recibirInactividadDonante(DonanteEvent donante) {
        this.eventoService.serNotificadoPorInactividad(donante);
    }

    @RabbitListener(queues = "${notificaciones.queues.asignacion-entidad}")
    public void recibirAsignacionEntidad(AsignacionEntidadEvent asignacionEntidad) {
        this.eventoService.serNotificadoPorAsignacion(asignacionEntidad);
    }

    @RabbitListener(queues = "${notificaciones.queues.asignacion-donante}")
    public void recibirAsignacionDonante(AsignacionDonanteEvent asignacionDonante) {
        this.eventoService.serNotificadoPorAsignacion(asignacionDonante);
    }

    @RabbitListener(queues = "${notificaciones.queues.cumplimiento-mision}")
    public void recibirCumplimientoMision(CumplimientoMisionEvent cumplimientoMision) {
        this.eventoService.serNotificadoPorCumplimientoMision(cumplimientoMision);
    }

    @RabbitListener(queues = "${notificaciones.queues.cambio-categoria}")
    public void recibirCambioCategoria(CambioCategoriaEvent cambioCategoria) {
        this.eventoService.serNotificadoPorCambioCategoria(cambioCategoria);
    }
}
