package ar.edu.utn.frba.ddsi.incentivos.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bienes")
public class Bien {
    @Id
    private Long id;
    @Column(name = "descripcion",  nullable = false)
    private String descripcion;
    @Column(name = "cantidad")
    private Integer cantidad;

    public Bien(Long id, String descripcion) {
        this(id, descripcion, null);
    }

    public int cantidadDonada() {
        return cantidad == null ? 0 : Math.max(0, cantidad);
    }
}
