package ar.edu.utn.frba.ddsi.donaciones.dto.output;

import java.util.List;

public record DonacionParaPlanificacionDTO(Long id, Long registroDonacionId, Long donanteId,
        Long donanteUsuarioId, String nombreDonante, String estado, List<Bien> bienes,
        Destino entidadAsignada, List<Contacto> contactosDonante,
        Double pesoTotalKg, Double volumenTotalM3) {
    public record Bien(Long id, String descripcion, String unidad, Integer cantidad) {}
    public record Contacto(String medio, String contacto, Boolean predeterminado) {}
    public record Destino(Long id, Long usuarioId, String razonSocial, String ciudad, String provincia,
            Double latitud, Double longitud, String direccion, List<Contacto> contactos) {}
}
