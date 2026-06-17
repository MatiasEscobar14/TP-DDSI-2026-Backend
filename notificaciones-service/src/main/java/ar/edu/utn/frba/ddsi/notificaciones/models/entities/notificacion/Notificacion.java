package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Notificacion {
    @Setter
    private Long id;
    private Destinatario destinatario;
    private String contactoDestino;
    private String asunto;
    private String mensaje;
    private MedioNotificacion medioNotificacion;
    private List<EstadoNotificacion> historialEstados;
    @Setter
    private Boolean intentadoAlternativo;

    public Notificacion(Destinatario destinatario, String contactoDestino, String asunto, String mensaje, MedioNotificacion medioNotificacion) {
        this.destinatario = destinatario;
        this.contactoDestino = contactoDestino;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.medioNotificacion = medioNotificacion;
        this.historialEstados = new ArrayList<>();
        this.intentadoAlternativo = false;

        this.cambiarEstado(TipoEstadoNotificacion.PENDIENTE, "Estado inicial");
    }

    public EstadoNotificacion estadoActual() {
        return this.historialEstados.getLast();
    }

    public void cambiarEstado(TipoEstadoNotificacion tipo, String descripcion) {
        EstadoNotificacion nuevoEstado = new EstadoNotificacion(tipo, descripcion);
        this.historialEstados.add(nuevoEstado);
    }

    public Integer cantidadReintentos() {
        long cantidad = this.historialEstados.stream()
                .filter(e -> e.getTipoEstado() == TipoEstadoNotificacion.FALLIDA)
                .count();
        return (int) Math.max(0, cantidad - 1);
    }
}
