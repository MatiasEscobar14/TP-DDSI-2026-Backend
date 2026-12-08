package ar.edu.utn.frba.ddsi.logistica.dtos.input;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ar.edu.utn.frba.ddsi.logistica.events.dto.ContactoDTO;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionPlanificacionDTO(Long id, List<BienPlanificacionDTO> bienes, String nombreDonante,
        String estado, EntidadAsignadaPlanificacionDTO entidadAsignada, Long registroDonacionId,
        Long donanteId, Long donanteUsuarioId, List<ContactoDTO> contactosDonante, Double pesoTotalKg, Double volumenTotalM3) {
    public DonacionPlanificacionDTO(Long id, List<BienPlanificacionDTO> bienes, String nombre, String estado, EntidadAsignadaPlanificacionDTO entidad) {
        this(id, bienes, nombre, estado, entidad, null, null, null, List.of(), null, null);
    }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BienPlanificacionDTO(Long id, String descripcion, String unidad, Integer cantidad, Double pesoTotalKg, Double volumenTotalM3) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntidadAsignadaPlanificacionDTO(Long id, String razonSocial, String ciudad, String provincia,
            Double latitud, Double longitud, String direccion, Long usuarioId, List<ContactoDTO> contactos) {
        public EntidadAsignadaPlanificacionDTO(Long id, String nombre, String ciudad, String provincia, Double lat, Double lon, String direccion) {
            this(id, nombre, ciudad, provincia, lat, lon, direccion, null, List.of());
        }
    }
}
