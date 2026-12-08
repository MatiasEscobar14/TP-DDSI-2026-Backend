package ar.edu.utn.frba.ddsi.incentivos.security;

import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.security.core.Authentication;

@Component("accesoEstadisticas")
@RequiredArgsConstructor
public class AccesoEstadisticas {
    private final IDonanteRepository donantes;

    public boolean esTitular(long donanteId, Authentication autenticacion) {
        return autenticacion != null && autenticacion.isAuthenticated()
                && autenticacion.getPrincipal() instanceof UsuarioToken usuario
                && usuario.usuarioId() != null
                && donantes.existsByIdAndUsuarioId(donanteId, usuario.usuarioId());
    }
}
