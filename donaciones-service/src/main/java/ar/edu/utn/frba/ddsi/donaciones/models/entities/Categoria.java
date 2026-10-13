package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(name = "nombre", nullable = false)
    private String nombre;
    // Si son nuevos o usados
    @Column(name = "requiere_estado", nullable = false)
    private boolean requiereEstado;
    // Si tienen fecha de vencimiento
    @Column(name = "perecedera", nullable = false)
    private boolean perecedera;
}
