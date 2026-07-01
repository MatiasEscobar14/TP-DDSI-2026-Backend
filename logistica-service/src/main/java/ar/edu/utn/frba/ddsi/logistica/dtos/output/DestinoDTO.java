package ar.edu.utn.frba.ddsi.logistica.dtos.output;

import java.util.List;

public record DestinoDTO(
        Long idEntidadBeneficiaria,
        List<Long> idsDonaciones
) {}