package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "registro_donacion")
public class RegistroDonacion {
    @Id
    private Long id;
    @ManyToOne
    @JoinColumn(name = "donante_id", referencedColumnName = "id", nullable = false)
    private Donante donante;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "registro_donacion_id", nullable = false)
    private List<Donacion> donaciones;

    public void agregarDonacion(Donacion donacion) {
        this.donaciones.add(donacion);
    }
}
