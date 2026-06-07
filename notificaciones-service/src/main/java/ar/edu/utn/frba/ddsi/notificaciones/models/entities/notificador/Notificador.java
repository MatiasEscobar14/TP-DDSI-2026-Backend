package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.IEstrategiaNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.TipoEstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Notificador {
    private IEstrategiaNotificador estrategiaNotificador;
    private List<Notificacion> notificacionesCompletadas;

    public Notificador(IEstrategiaNotificador estrategiaNotificador) {
        this.estrategiaNotificador = estrategiaNotificador;
        this.notificacionesCompletadas = new ArrayList<>();
    }

    public void agregarNotificacion(Notificacion notificacion) {
        this.notificacionesCompletadas.add(notificacion);
    }

    public Boolean notificarUsuario(Notificacion notificacion) {
        Boolean resultado = this.estrategiaNotificador.notificarUsuario(notificacion.getContactoDestino(), notificacion.getAsunto(), notificacion.getMensaje());

        if (resultado) {
            notificacion.cambiarEstado(TipoEstadoNotificacion.ENVIADA, "Se completo el envío");
            this.agregarNotificacion(notificacion);
        } else {
            notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "No se pudo realizar el envío");
        }

        return resultado;
    }
}
