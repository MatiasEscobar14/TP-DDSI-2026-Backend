package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
@Data
@Document("ejecuciones_planificacion")
public class EjecucionPlanificacion {
    @Id private String id;
    private String estado = "PENDIENTE";
    private Instant creada = Instant.now();
    private String error;
    private java.util.List<Long> donacionIds = java.util.List.of();
    private java.util.List<String> camionIds = java.util.List.of();
}
