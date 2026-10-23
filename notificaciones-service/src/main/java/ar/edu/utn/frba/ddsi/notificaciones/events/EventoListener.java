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

    @RabbitListener(queues = "${notificaciones.queues.inicio-ruta}")
    public void recibirInicioRuta(InicioRutaEvent inicioRuta) {
        this.eventoService.serNotificadoPorInicioRuta(inicioRuta);
    }

    @RabbitListener(queues = "${notificaciones.queues.entrega-exitosa}")
    public void recibirEntregaExitosa(EntregaExitosaEvent entregaExitosa) {
        this.eventoService.serNotificadoPorEntregaExitosa(entregaExitosa);
    }

    @RabbitListener(queues = "${notificaciones.queues.entrega-fallida}")
    public void recibirEntregaFallida(EntregaFallidaEvent entregaFallida) {
        this.eventoService.serNotificadoPorEntregaFallida(entregaFallida);
    }

    @RabbitListener(queues = "${notificaciones.queues.bienvenida-donante}")
    public void recibirBienvenidaDonante(BienvenidaDonanteEvent bienvenidaDonante) {
        this.eventoService.serNotificadoPorBienvenidaDonante(bienvenidaDonante);
    }
}
