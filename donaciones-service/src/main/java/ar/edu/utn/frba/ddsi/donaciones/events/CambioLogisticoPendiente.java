package ar.edu.utn.frba.ddsi.donaciones.events;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "cambios_logisticos_pendientes")
@Getter @NoArgsConstructor
public class CambioLogisticoPendiente {
    @Id private UUID id;
    @Column(columnDefinition = "TEXT", nullable = false) private String payload;
    public CambioLogisticoPendiente(UUID id, String payload) { this.id = id; this.payload = payload; }
}
