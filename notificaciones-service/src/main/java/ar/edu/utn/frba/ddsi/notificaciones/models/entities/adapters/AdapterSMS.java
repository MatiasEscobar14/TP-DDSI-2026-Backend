package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import org.springframework.stereotype.Component;

@Component
public class AdapterSMS implements IAdapterNotificador {
    private AdaptadaSMS adaptadaSMS;

    public AdapterSMS(AdaptadaSMS adaptadaSMS) {
        this.adaptadaSMS = adaptadaSMS;
    }

    @Override
    public Boolean notificar(Destinatario destinatario, String asunto, String mensaje) {
        return this.adaptadaSMS.enviarSMS(destinatario, mensaje);
    }
}
