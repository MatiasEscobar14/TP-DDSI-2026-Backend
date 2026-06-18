package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.ContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.input.UbicacionDTO;
import java.time.LocalDateTime;
import java.util.List;

public record EntidadDTO(
    Long id,

    String razonSocial,

    UbicacionDTO ubicacion,

    List<ContactoDTO> contactosRepresentantes,

    Integer necesidadesPendientes,

    Integer necesidadesCompletadas,

    Integer donacionesUltimoTrimestre,

    LocalDateTime fechaCreacion,

    LocalDateTime fechaUltimaModificacion
){}
