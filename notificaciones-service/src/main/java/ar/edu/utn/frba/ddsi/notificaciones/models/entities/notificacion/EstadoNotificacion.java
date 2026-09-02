package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class EstadoNotificacion {
    @Enumerated(value = EnumType.STRING)
    @Column(name = "tipo_estado")
    private TipoEstadoNotificacion tipoEstado;

    @Column(name = "fecha_hora_cambio")
    private LocalDateTime fechaHoraCambio;

    @Column(name = "descripcion")
    private String descripcion;

    public EstadoNotificacion(TipoEstadoNotificacion tipoEstado, String descripcion) {
        this.tipoEstado = tipoEstado;
        this.fechaHoraCambio = LocalDateTime.now();
        this.descripcion = descripcion;
    }
}

