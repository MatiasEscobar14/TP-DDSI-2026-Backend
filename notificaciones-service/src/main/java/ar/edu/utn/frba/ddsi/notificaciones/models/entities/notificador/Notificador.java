package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.IEstrategiaNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Notificador {
    private IEstrategiaNotificador estrategiaNotificador;
    private List<Notificacion> notificacionesPendientes;
    private List<Notificacion> notificacionesCompletadas;

    public Notificador(IEstrategiaNotificador estrategiaNotificador) {
        this.estrategiaNotificador = estrategiaNotificador;
        this.notificacionesPendientes = new ArrayList<>();
        this.notificacionesCompletadas = new ArrayList<>();
    }

    public void agregarNotificacion(Notificacion notificacion) {
        this.notificacionesPendientes.add(notificacion);
    }

    public void notificacionCompletada(Notificacion notificacion) {
        notificacion.setCompletado(true);
        this.notificacionesPendientes.remove(notificacion);
        this.notificacionesCompletadas.add(notificacion);
    }

    public Boolean notificarUsuario(Destinatario destinatario, Notificacion notificacion) {
        Boolean resultado = this.estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje());

        if (!resultado) {
            // TODO
        }

        this.notificacionCompletada(notificacion);
        return resultado;
    }
}
