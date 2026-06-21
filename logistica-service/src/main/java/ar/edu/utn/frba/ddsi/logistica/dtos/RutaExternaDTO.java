package ar.edu.utn.frba.ddsi.logistica.dtos;

import lombok.Data;

import java.util.List;

@Data
public class RutaExternaDTO {
    private Long idCamion;
    private List<DestinoDTO> destinos; // Aquí viene la lista ordenada

    @Data
    public static class DestinoDTO {
        private Long idEntidadBeneficiaria;
        private List<Long> idsDonaciones; // Lo que se entrega en este destino
    }
}
