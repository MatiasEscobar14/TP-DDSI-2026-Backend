package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.TipoNecesidad;
import java.time.LocalDate;

public record NecesidadDTO(
    Long id,
    String descripcion,
    TipoNecesidad tipoNecesidad,
    Boolean completada,
    Integer frecuenciaEnDias,
    Integer cantidadRequerida,
    Integer cantidadSatisfecha,
    SubCategoriaDTO subCategoria,
    Long entidadBeneficiariaId,
    String entidadBeneficiaria,
    LocalDate fechaInicioPeriodo     // Solo en recurrentes: inicio del periodo vigente (vence a los "frecuenciaEnDias")
){}
