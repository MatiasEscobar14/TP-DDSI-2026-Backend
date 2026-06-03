package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public interface IAdapterWPP {
    Boolean notificar(Destinatario destinatario, String asunto, String mensaje);
}
