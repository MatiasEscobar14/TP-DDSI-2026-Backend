package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;

import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Ubicacion;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "depositos")
public class Deposito {
    @Id
    private String id;
    private String nombre;
    private Ubicacion ubicacion;
}
