package ar.edu.utn.frba.ddsi.logistica.dtos.input;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** Contrato de lectura del listado filtrado de Donaciones. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionPlanificacionDTO(
        Long id,
        List<BienPlanificacionDTO> bienes,
        String nombreDonante,
        String estado,
        EntidadAsignadaPlanificacionDTO entidadAsignada
) {
    // TODO: coordinar con Donaciones la incorporación de pesoTotalKg y volumenTotalM3
    // en cada bien. Son totales del renglón (incluyen cantidad), no valores unitarios.
    // Para KILOGRAMO/GRAMO el peso puede obtenerse de cantidad y unidad;
    // para UNIDAD se necesita pesoTotalKg. El volumen debe informarse en todos los casos.
    // Hasta actualizar Donaciones estos campos pueden ser null; no reemplazarlos por cero.
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BienPlanificacionDTO(
            Long id, String descripcion, String unidad, Integer cantidad,
            Double pesoTotalKg, Double volumenTotalM3
    ) {}

    // TODO: coordinar con Donaciones la incorporación de direccion a entidadAsignada.
    // Debe contener la dirección de calle completa, además de las coordenadas existentes.
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntidadAsignadaPlanificacionDTO(
            Long id, String razonSocial, String ciudad, String provincia,
            Double latitud, Double longitud, String direccion
    ) {}
}
