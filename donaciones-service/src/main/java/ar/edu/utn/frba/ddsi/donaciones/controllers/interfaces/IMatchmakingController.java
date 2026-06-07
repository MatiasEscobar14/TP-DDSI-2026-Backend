package ar.edu.utn.frba.ddsi.donaciones.controllers.interfaces;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;

public interface IMatchmakingController {

    ResultadoMatchmaking obtenerResultadosAlgoritmo(Long idDonacion);
}
