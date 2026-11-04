package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "camiones")
public class Camion {

    @Id
    private String id;

    private String codigo;
    private String patente;
    private String conductor;
    private Double capacidadVolumen; // m^3
    private Double altura; // m
    private Double capacidadCarga; //Kg
    private Boolean estaEnDeposito;
    private UbicacionCamion ubicacionActual;

}
