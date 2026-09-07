package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "ubicacion")
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "pais", nullable = false)
    private String pais;
    @Column(name = "provincia", nullable = false)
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
