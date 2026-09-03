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
    private Long idCamion;
    private String codigo;
    private String patente;
    private Integer capacidadVolumen; // m^3
    private Integer altura; // m
    private Integer capacidadCarga; //Kg
    private Boolean estaEnDeposito;
    private UbicacionCamion ubicacionActual;

}
