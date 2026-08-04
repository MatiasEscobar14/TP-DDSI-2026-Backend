package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Camion {

    private Long idCamion;
    private String codigo;
    private String patente;
    private Integer capacidadVolumen; // m^3
    private Integer altura; // m
    private Integer capacidadCarga; //Kg
    private Boolean estaEnDeposito;
    private UbicacionCamion ubicacionActual;

}
