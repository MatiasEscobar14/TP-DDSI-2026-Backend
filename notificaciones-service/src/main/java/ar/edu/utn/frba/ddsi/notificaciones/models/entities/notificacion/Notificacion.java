package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Notificacion {
    private Long destinatario;
    private String mensaje;
    private MedioNotificacion medioNotificacion;
    @Setter
    private Boolean completado;

    public Notificacion(Long destinatario, String mensaje, MedioNotificacion medioNotificacion) {
        this.destinatario = destinatario;
        this.mensaje = mensaje;
        this.medioNotificacion = medioNotificacion;
        this.completado = false;
    }
}
