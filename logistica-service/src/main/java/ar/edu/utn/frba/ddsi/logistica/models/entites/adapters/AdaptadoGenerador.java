package ar.edu.utn.frba.ddsi.logistica.models.entites.adapters;

import ar.edu.utn.frba.ddsi.logistica.dtos.RutaExternaDTO;

import java.util.ArrayList;
import java.util.List;

public class AdaptadoGenerador {
    private String apiExterna;

    public List<RutaExternaDTO> generarRuta(List<Long> idsDonaciones, List<Long> idsCamiones) {
        // AQUÍ IRÍA LA LLAMADA REAL A LA API EXTERNA
        //TODO
        return new ArrayList<>();
    }
}
