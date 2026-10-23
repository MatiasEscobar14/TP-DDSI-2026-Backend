package ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion;

public record UsuarioRegistradoDTO(
    Long usuarioId,
    String nombreDeUsuario,
    String rol
) {
}
