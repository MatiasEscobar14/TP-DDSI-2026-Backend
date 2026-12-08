package ar.edu.utn.frba.ddsi.donaciones.services.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;

import java.util.List;

public interface IMatchmakingService {
    void ejecutarMatchmakingDiario();
    ResultadoMatchmaking obtenerMatchmakingParaDonacion(Long idDonacion);
    List<ResultadoMatchmaking> obtenerResultadosParaDonaciones(List<Long> idsDonacion);
    ResultadoMatchmaking procesarADemanda(Long idDonacion);
    DonacionDTO confirmarAsignacion(Long idDonacion, Long idNecesidad, String usuarioResponsable);
}
