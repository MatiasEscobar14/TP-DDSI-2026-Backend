package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.IAdapterWPP;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class EstrategiaNotificadorWPP implements IEstrategiaNotificador {

    private IAdapterWPP adapterWPP;

    public EstrategiaNotificadorWPP(IAdapterWPP adapterWPP) {
        this.adapterWPP = adapterWPP;
    }

    @Override
    public Boolean notificarUsuario(String contacto, String asunto, String mensaje) {
        return this.adapterWPP.notificar(contacto, asunto, mensaje);
    }
}
