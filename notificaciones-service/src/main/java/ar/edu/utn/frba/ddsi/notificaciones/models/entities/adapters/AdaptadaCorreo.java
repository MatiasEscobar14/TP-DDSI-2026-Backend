package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import org.springframework.stereotype.Component;

@Component
public class AdaptadaCorreo {
    public Boolean enviarCorreo(Destinatario destinatario, String mensaje) { return false; }
}
