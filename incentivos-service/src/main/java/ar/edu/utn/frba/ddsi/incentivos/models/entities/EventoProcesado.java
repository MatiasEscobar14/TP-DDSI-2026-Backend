package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import ar.edu.utn.frba.ddsi.incentivos.models.enums.TipoEventoProcesado;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "eventos_procesados")
public class EventoProcesado {
    @Id
    @Column(name = "event_id")
    UUID eventId;
    @Column(name = "fecha_procesamiento")
    LocalDateTime fechaProcesamiento;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento_procesado")
    TipoEventoProcesado tipoEventoProcesado;
}
