package ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import jakarta.validation.constraints.Positive;

public record NecesidadUpdateDTO(
    Long subCategoriaId,

    @Positive(message = "La frecuencia debe ser mayor a 0")
    Integer frecuenciaEnDias,

    String descripcion,

    TipoNecesidad tipoNecesidad,

    Boolean completada,

    @Positive(message = "La cantidad requerida debe ser mayor a 0")
    Integer cantidadRequerida
){}
