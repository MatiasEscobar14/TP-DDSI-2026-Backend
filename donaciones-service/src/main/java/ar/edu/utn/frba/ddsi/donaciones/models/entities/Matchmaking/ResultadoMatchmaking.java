package ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Necesidad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoMatchmaking {
    private Long id;
    private Long idDonacion;
    private List<Necesidad> necesidadesResultado;

    public ResultadoMatchmaking(Long idDonacion, List<Necesidad> necesidadesResultado) {
        this.idDonacion = idDonacion;
        this.necesidadesResultado = necesidadesResultado;
    }
}