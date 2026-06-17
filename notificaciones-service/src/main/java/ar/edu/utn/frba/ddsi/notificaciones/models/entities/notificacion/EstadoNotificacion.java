package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class EstadoNotificacion {
    private TipoEstadoNotificacion tipoEstado;
    private LocalDateTime fechaHoraCambio;
    private String descripcion;

    public EstadoNotificacion(TipoEstadoNotificacion tipoEstado, String descripcion) {
        this.tipoEstado = tipoEstado;
        this.fechaHoraCambio = LocalDateTime.now();
        this.descripcion = descripcion;
    }
}
