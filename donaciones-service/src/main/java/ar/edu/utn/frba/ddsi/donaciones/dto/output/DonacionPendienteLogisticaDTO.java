package ar.edu.utn.frba.ddsi.donaciones.dto.output;
public record DonacionPendienteLogisticaDTO(Long id, String descripcion, Long entidadBeneficiariaId,
        String entidadBeneficiaria, String estado, Double pesoTotalKg, Double volumenTotalM3,
        boolean medidasPendientes, boolean elegibleParaPlanificacion) {}
