package ar.edu.utn.frba.ddsi.logistica.dtos.output;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
public record ParadaDTO(Integer orden, String idEntrega, Long idDonacion, Long entidadBeneficiariaId,
        String entidadBeneficiaria, String direccion, String latitud, String longitud, EstadoEntrega estado) {}
