package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;

public interface IAdapterCorreo {
    Boolean notificar(String contacto, String asunto, String mensaje);
}