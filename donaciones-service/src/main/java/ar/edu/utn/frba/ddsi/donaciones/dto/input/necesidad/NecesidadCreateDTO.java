package ar.edu.utn.frba.ddsi.donaciones.dto.input.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NecesidadCreateDTO(
    @NotNull(message = "La subcategoría es obligatoria")
    Long subCategoriaId,

    @Positive(message = "La frecuencia debe ser mayor a 0")
    Integer frecuenciaEnDias,

    @NotBlank(message = "La descripción es obligatoria")
    String descripcion,

    @NotNull(message = "El tipo de necesidad es obligatorio")
    TipoNecesidad tipoNecesidad,

    @NotNull(message = "La cantidad requerida es obligatoria")
    @Positive(message = "La cantidad requerida debe ser mayor a 0")
    Integer cantidadRequerida
){}
