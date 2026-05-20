package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.IAdapterNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class EstrategiaNotificadorWPP implements IEstrategiaNotificador {

    private IAdapterNotificador adapterWPP;

    public EstrategiaNotificadorWPP(IAdapterNotificador adapterWPP) {
        this.adapterWPP = adapterWPP;
    }

    @Override
    public Boolean notificarUsuario(Destinatario destinatario, String asunto, String mensaje) {
        return this.adapterWPP.notificar(destinatario, asunto, mensaje);
    }
}
