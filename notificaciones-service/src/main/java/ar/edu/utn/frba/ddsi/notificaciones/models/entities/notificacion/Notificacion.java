package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "notificacion")
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private Destinatario destinatario;

    @Column(name = "contacto_destino")
    private String contactoDestino;

    @Column(name = "asunto")
    private String asunto;

    @Column(name = "mensaje", columnDefinition = "TEXT")
    private String mensaje;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "medio_notificacion")
    private MedioNotificacion medioNotificacion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "notificacion_historial_estado", joinColumns = @JoinColumn(name = "notificacion_id"))
    private List<EstadoNotificacion> historialEstados;

    @Setter
    @Column(name = "intentado_alternativo")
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
