package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.PlanRouteDTO;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Relaciona la solicitud enviada con las entregas y camiones que espera el callback. */
@Data
@Document(collection = "planificaciones_rutas")
public class PlanificacionRutas {
    @Id
    private String id;
    private String ejecucionId;
    private PlanRouteDTO solicitud;
    private String estado = "PREPARADA";
    private String ultimoError;
}
