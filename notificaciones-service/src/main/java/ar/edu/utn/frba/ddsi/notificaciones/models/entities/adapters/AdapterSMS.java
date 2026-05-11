package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class AdapterSMS implements IAdapterNotificador {
    private AdaptadaSMS adaptadaSMS;

    public AdapterSMS(AdaptadaSMS adaptadaSMS) {
        this.adaptadaSMS = adaptadaSMS;
    }

    @Override
    public Boolean notificar(Destinatario destinatario, String mensaje) {
        return null;
    }
}
