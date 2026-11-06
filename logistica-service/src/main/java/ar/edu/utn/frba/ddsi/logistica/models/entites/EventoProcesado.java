package ar.edu.utn.frba.ddsi.logistica.models.entites;

import ar.edu.utn.frba.ddsi.logistica.models.enums.TipoEventoProcesado;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Document("eventos_procesados")
@AllArgsConstructor @Data
public class EventoProcesado {
    @Id
    UUID eventId;
    LocalDateTime fechaProcesamiento;
    TipoEventoProcesado tipoEventoProcesado;
}
