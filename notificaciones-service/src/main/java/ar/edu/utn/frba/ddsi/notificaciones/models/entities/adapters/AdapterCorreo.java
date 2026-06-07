package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import org.springframework.stereotype.Component;

@Component
public class AdapterCorreo implements IAdapterCorreo {
    private AdaptadaCorreo adaptadaCorreo;

    public AdapterCorreo(AdaptadaCorreo adaptadaCorreo) {
        this.adaptadaCorreo = adaptadaCorreo;
    }

    @Override
    public Boolean notificar(String contacto, String asunto, String mensaje) {
        return adaptadaCorreo.enviarCorreo(contacto, asunto, mensaje);
    }
}
