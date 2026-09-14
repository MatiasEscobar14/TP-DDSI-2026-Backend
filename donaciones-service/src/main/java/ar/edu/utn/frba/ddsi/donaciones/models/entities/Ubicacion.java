package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Ubicacion {
    @Column(name = "pais")
    private String pais;
    @Column(name = "provincia")
    private String provincia;
    @Column
    private String ciudad;
    @Column(name = "codigo_postal")
    private String codigoPostal;
    @Column(name = "direccion")
    private String direccion;
    @Column(name = "latitud")
    private String latitud;
    @Column(name = "longitud")
    private String longitud;
}
