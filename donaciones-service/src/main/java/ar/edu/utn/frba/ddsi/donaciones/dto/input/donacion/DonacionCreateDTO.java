package ar.edu.utn.frba.ddsi.donaciones.dto.input.donacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.BienCreateDTO;
import java.util.List;

public record DonacionCreateDTO(
    String descripcion,
    Long donanteHumanoId,
    Long donanteJuridicoId,
    List<BienCreateDTO> bienes,
    Long representanteId
) {}
