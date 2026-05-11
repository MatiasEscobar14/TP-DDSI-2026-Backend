package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public class AdapterWPP implements IAdapterNotificador {
    private AdaptadaWPP adaptadaWPP;

    public AdapterWPP(AdaptadaWPP adaptadaWPP) {
        this.adaptadaWPP = adaptadaWPP;
    }

    @Override
    public Boolean notificar(Destinatario destinatario, String mensaje) {
        return null;
    }
}
