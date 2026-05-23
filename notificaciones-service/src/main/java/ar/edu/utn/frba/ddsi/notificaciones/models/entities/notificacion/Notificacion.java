package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class Notificacion {
    @Setter
    private Long id;
    private Destinatario destinatario;
    private String asunto;
    private String mensaje;
    private MedioNotificacion medioNotificacion;
    @Setter
    private EstadoNotificacion estado;
    @Setter
    private LocalDateTime fechaEnvio;

    public Notificacion(Destinatario destinatario, String asunto, String mensaje, MedioNotificacion medioNotificacion) {
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.medioNotificacion = medioNotificacion;
        this.estado = EstadoNotificacion.PENDIENTE;
    }
}
