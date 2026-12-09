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
@Table(
        name = "notificacion",
        indexes = {
                @Index(name = "idx_notificacion_usuario_id", columnList = "destinatario_usuario_id"),
                @Index(name = "idx_notificacion_estado_actual", columnList = "estado_actual")
        }
)
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Setter
    @Column(name = "clave_evento_destinatario", unique = true, length = 36)
    private String claveEventoDestinatario;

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

    @Enumerated(value = EnumType.STRING)
    @Column(name = "estado_actual")
    private TipoEstadoNotificacion estadoActual;

    @Column(name = "cantidad_fallos")
    private Integer cantidadFallos = 0;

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
        this.cantidadFallos = 0;
        this.intentadoAlternativo = false;

        this.cambiarEstado(TipoEstadoNotificacion.PENDIENTE, "Estado inicial");
    }

    public EstadoNotificacion estadoActual() {
        return this.historialEstados.getLast();
    }

    public void cambiarEstado(TipoEstadoNotificacion tipo, String descripcion) {
        EstadoNotificacion nuevoEstado = new EstadoNotificacion(tipo, descripcion);
        this.historialEstados.add(nuevoEstado);
        this.estadoActual = tipo;
        if (tipo == TipoEstadoNotificacion.FALLIDA) {
            this.cantidadFallos = (this.cantidadFallos == null ? 0 : this.cantidadFallos) + 1;
        }
    }

    public Integer cantidadReintentos() {
        long cantidad = this.historialEstados.stream()
                .filter(e -> e.getTipoEstado() == TipoEstadoNotificacion.FALLIDA)
                .count();
        return (int) Math.max(0, cantidad - 1);
    }
}
