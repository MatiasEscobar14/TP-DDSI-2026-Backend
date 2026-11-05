package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;

public interface IMatchmakingService {
    void ejecutarMatchmakingDiario();
    ResultadoMatchmaking obtenerMatchmakingParaDonacion(Long idDonacion);
    ResultadoMatchmaking procesarADemanda(Long idDonacion);
    DonacionDTO confirmarAsignacion(Long idDonacion, Long idNecesidad, String usuarioResponsable);
}
