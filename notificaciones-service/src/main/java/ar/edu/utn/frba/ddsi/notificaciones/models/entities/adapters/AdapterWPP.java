package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import org.springframework.stereotype.Component;

@Component
public class AdapterWPP implements IAdapterWPP {
    private AdaptadaWPP adaptadaWPP;

    public AdapterWPP(AdaptadaWPP adaptadaWPP) {
        this.adaptadaWPP = adaptadaWPP;
    }

    @Override
    public Boolean notificar(String contacto, String asunto, String mensaje) {
        return this.adaptadaWPP.enviarWPP(contacto, mensaje);
    }
}
