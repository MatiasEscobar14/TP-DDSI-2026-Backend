package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.IEstrategiaNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.TipoEstadoNotificacion;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

public class Notificador {
    private static final int MAX_COMPLETADAS_EN_MEMORIA = 100;

    @Getter
    private final IEstrategiaNotificador estrategiaNotificador;
    private final Deque<Notificacion> notificacionesCompletadas;

    public Notificador(IEstrategiaNotificador estrategiaNotificador) {
        this.estrategiaNotificador = estrategiaNotificador;
        this.notificacionesCompletadas = new ConcurrentLinkedDeque<>();
    }

    public List<Notificacion> getNotificacionesCompletadas() {
        return new ArrayList<>(this.notificacionesCompletadas);
    }

    public void agregarNotificacion(Notificacion notificacion) {
        this.notificacionesCompletadas.addLast(notificacion);
        while (this.notificacionesCompletadas.size() > MAX_COMPLETADAS_EN_MEMORIA) {
            this.notificacionesCompletadas.pollFirst();
        }
    }

    public Boolean notificarUsuario(Notificacion notificacion) {
        Boolean resultado = this.estrategiaNotificador.notificarUsuario(
                notificacion.getContactoDestino(),
                notificacion.getAsunto(),
                notificacion.getMensaje()
        );

        if (Boolean.TRUE.equals(resultado)) {
            notificacion.cambiarEstado(TipoEstadoNotificacion.ENVIADA, "Se completo el envío");
            this.agregarNotificacion(notificacion);
        } else {
            notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "No se pudo realizar el envío");
        }

        return resultado;
    }
}
