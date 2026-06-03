package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.IAdapterSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class EstrategiaNotificadorSMS implements IEstrategiaNotificador {

    private IAdapterSMS adapterSMS;

    public EstrategiaNotificadorSMS(IAdapterSMS adapterSMS) {
        this.adapterSMS = adapterSMS;
    }

    @Override
    public Boolean notificarUsuario(Destinatario destinatario, String asunto, String mensaje) {
        return this.adapterSMS.notificar(destinatario, asunto, mensaje);
    }
}
