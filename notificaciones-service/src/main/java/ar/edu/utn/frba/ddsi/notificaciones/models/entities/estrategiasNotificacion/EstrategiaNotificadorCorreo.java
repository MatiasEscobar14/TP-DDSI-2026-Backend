package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.IAdapterNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class EstrategiaNotificadorCorreo implements IEstrategiaNotificador {

    private IAdapterNotificador adapterCorreo;

    public EstrategiaNotificadorCorreo(IAdapterNotificador adapterCorreo) {
        this.adapterCorreo = adapterCorreo;
    }

    @Override
    public Boolean notificarUsuario(Destinatario destinatario, String asunto, String mensaje) {
        return this.adapterCorreo.notificar(destinatario, asunto, mensaje);
    }
}
