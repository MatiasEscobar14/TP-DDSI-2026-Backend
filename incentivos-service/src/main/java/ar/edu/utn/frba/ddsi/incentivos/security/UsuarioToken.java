package ar.edu.utn.frba.ddsi.incentivos.security;

public record UsuarioToken(
        Long usuarioId,
        String username
) implements java.io.Serializable {
}
