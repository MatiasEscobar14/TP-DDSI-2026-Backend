package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "resultado_matchmaking")
public class ResultadoMatchmaking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_donacion")
    private Long idDonacion;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "resultado_necesidades",
            joinColumns = @JoinColumn(name = "resultado_id"),
            inverseJoinColumns = @JoinColumn(name = "necesidad_id")
    )
    private List<Necesidad> necesidadesResultado;

    public ResultadoMatchmaking(Long idDonacion, List<Necesidad> necesidadesResultado) {
        this.idDonacion = idDonacion;
        this.necesidadesResultado = necesidadesResultado;
    }
}