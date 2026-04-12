package ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion;

public interface IEstrategiaNotificador {
    public Boolean notificarUsuario(Long destinatario, String mensaje);
}