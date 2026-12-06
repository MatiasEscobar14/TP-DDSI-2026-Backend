package ar.edu.utn.frba.ddsi.logistica.dtos.output;

public record EntregaFiltroDTO(
        String id,
        String estado,
        String rutaId,
        Integer ordenParada,
        String patenteCamion,
        String conductor,
        Double pesoKg
) {}