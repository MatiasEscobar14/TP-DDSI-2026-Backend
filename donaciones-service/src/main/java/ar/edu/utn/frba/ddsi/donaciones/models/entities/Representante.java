package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import jakarta.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "representante")
public class Representante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre", nullable = false)
    private String nombre;
    @Column(name = "apellido", nullable = false)
    private String apellido;
    @Column(name = "cargo", nullable = false)
    private String cargo;
    @Column(name = "telefono", nullable = false)
    private String telefono;
    //TODO: DEFINIR SI UN REPRESENTANTE PUEDE ESTAR EN MAS DE UNA ENTIDAD
    //private List<PersonaJuridica> personaJuridicas;
}
