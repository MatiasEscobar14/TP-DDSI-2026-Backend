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
    @Transient
    private String provincia;
    @Transient
    private String ciudad;
    @Column(name = "codigo_postal", nullable = false)
    private String codigoPostal;
    @Column(name = "direccion", nullable = false)
    private String direccion;
    @Transient
    private String latitud;
    @Transient
    private String longitud;
}
