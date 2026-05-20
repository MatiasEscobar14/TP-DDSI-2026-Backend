package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public interface IEstrategiaNotificador {
    public Boolean notificarUsuario(Destinatario destinatario, String asunto, String mensaje);
}