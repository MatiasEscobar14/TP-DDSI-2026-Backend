package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.IAdapterNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class NotificadorWPP implements IEstrategiaNotificador {

    private IAdapterNotificador adapterWPP;

    public NotificadorWPP(IAdapterNotificador adapterWPP) {
        this.adapterWPP = adapterWPP;
    }

    @Override
    public Boolean notificarUsuario(Destinatario destinatario, String mensaje) {
        return this.adapterWPP.notificar(destinatario, mensaje);
    }
}
