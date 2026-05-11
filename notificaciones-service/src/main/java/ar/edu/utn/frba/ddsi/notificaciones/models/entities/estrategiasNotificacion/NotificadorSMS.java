package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.IAdapterNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class NotificadorSMS implements IEstrategiaNotificador {

    private IAdapterNotificador adapterSMS;

    public NotificadorSMS(IAdapterNotificador adapterSMS) {
        this.adapterSMS = adapterSMS;
    }

    @Override
    public Boolean notificarUsuario(Destinatario destinatario, String mensaje) {
        return this.adapterSMS.notificar(destinatario, mensaje);
    }
}
