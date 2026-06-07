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
    // O directamente la entidad Donacion
    private Long idDonacion;
    private List<Necesidad> resultadoAlgoritmos;

    public ResultadoMatchmaking(Long idDonacion, List<Necesidad> resultadoAlgoritmos) {
        this.idDonacion = idDonacion;
        this.resultadoAlgoritmos = resultadoAlgoritmos;
    }
}