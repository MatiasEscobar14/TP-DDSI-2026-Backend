package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class AdapterCorreo implements IAdapterNotificador{
    private AdaptadaCorreo adaptadaCorreo;

    public AdapterCorreo(AdaptadaCorreo adaptadaCorreo) {
        this.adaptadaCorreo = adaptadaCorreo;
    }

    @Override
    public Boolean notificar(Destinatario destinatario, String mensaje) {
        return null;
    }
}
