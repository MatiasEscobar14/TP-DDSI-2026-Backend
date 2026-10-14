package ar.edu.utn.frba.ddsi.donaciones.security;

import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Chequeos de dueño para usar en @PreAuthorize
 * Un id inexistente devuelve false: quien no es admin recibe 403 y no puede averiguar qué ids existen.
 */
@Component("propietario")
@RequiredArgsConstructor
public class Propietario {

  private final IPersonaHumanaRepository personaHumanaRepository;
  private final IPersonaJuridicaRepository personaJuridicaRepository;
  private final IEntidadBeneficiariaRepository entidadRepository;

  public boolean esUsuario(Long usuarioId, Authentication authentication) {
    Long usuarioActual = usuarioId(authentication);
    return usuarioActual != null && usuarioActual.equals(usuarioId);
  }

  public boolean esPersonaHumana(Long idPersona, Authentication authentication) {
    Long usuarioActual = usuarioId(authentication);
    return usuarioActual != null && idPersona != null
        && personaHumanaRepository.existsByIdAndUsuarioId(idPersona, usuarioActual);
  }

  public boolean esPersonaJuridica(Long idPersona, Authentication authentication) {
    Long usuarioActual = usuarioId(authentication);
    return usuarioActual != null && idPersona != null
        && personaJuridicaRepository.existsByIdAndUsuarioId(idPersona, usuarioActual);
  }

  public boolean esDeEntidad(Long idEntidad, Authentication authentication) {
    Long usuarioActual = usuarioId(authentication);
    return usuarioActual != null && idEntidad != null
        && entidadRepository.existsByIdAndUsuarioId(idEntidad, usuarioActual);
  }

  private Long usuarioId(Authentication authentication) {
    if (authentication != null && authentication.getPrincipal() instanceof UsuarioToken usuario) {
      return usuario.usuarioId();
    }
    return null;
  }
}
