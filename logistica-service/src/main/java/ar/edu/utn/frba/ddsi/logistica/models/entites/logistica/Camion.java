package ar.edu.utn.frba.ddsi.logistica.models.entites.logistica;


import lombok.Data;

@Data
public class Camion {
    private Long idCamion;
    private String patente;
    private Integer capacidadVolumen;
    private Integer altura;
    private Integer capacidadCarga;
    private Boolean estaEnDeposito;

}
