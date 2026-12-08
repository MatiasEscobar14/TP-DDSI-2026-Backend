package ar.edu.utn.frba.ddsi.donaciones.events;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "eventos_publicados")
@Getter @Setter @NoArgsConstructor
public class EventoPublicado {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventoId;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "event_type", nullable = false, length = 100)
    private TipoEventoPublicado TipoEvento;
    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDateTime fechaPublicacion;

    @Column(columnDefinition = "TEXT")
    private String payload;
    private String exchangeDestino;
    private String routingKey;
    private Boolean pendiente = false;

    public EventoPublicado(UUID eventoId, TipoEventoPublicado TipoEvento, LocalDateTime fechaPublicacion) {
        this.eventoId = eventoId;
        this.TipoEvento = TipoEvento;
        this.fechaPublicacion = fechaPublicacion;
    }
}
