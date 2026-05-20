package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public interface IAdapterNotificador {
    public Boolean notificar(Destinatario destinatario, String asunto, String mensaje);
}