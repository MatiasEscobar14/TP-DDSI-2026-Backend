package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

public class NotificadorSMS implements IEstrategiaNotificador {

    @Override
    public Boolean notificarUsuario(Long destinatario, String mensaje) {
        return null;
    }
}
