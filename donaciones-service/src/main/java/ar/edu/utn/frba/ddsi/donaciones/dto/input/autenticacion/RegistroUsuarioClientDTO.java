package ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion;

public record RegistroUsuarioClientDTO(
    String nombreDeUsuario,
    String contrasenia,
    String rol
) {
}
