package ar.edu.utn.frba.ddsi.donaciones.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IPersonaJuridicaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class PropietarioTest {

  private static final Long USUARIO_ID = 10L;

  @Mock
  private IPersonaHumanaRepository personaHumanaRepository;

  @Mock
  private IPersonaJuridicaRepository personaJuridicaRepository;

  @Mock
  private IEntidadBeneficiariaRepository entidadRepository;

  @InjectMocks
  private Propietario propietario;

  @Test
  @DisplayName("El usuario del token es dueño de su entidad")
  void esDeEntidadPropia() {
    when(entidadRepository.existsByIdAndUsuarioId(1L, USUARIO_ID)).thenReturn(true);

    assertTrue(propietario.esDeEntidad(1L, autenticado(USUARIO_ID)));
  }

  @Test
  @DisplayName("Una entidad de otro usuario o inexistente no es propia")
  void esDeEntidadAjena() {
    when(entidadRepository.existsByIdAndUsuarioId(2L, USUARIO_ID)).thenReturn(false);

    assertFalse(propietario.esDeEntidad(2L, autenticado(USUARIO_ID)));
  }

  @Test
  @DisplayName("El usuario del token es dueño de su persona humana y jurídica")
  void esPersonaPropia() {
    when(personaHumanaRepository.existsByIdAndUsuarioId(3L, USUARIO_ID)).thenReturn(true);
    when(personaJuridicaRepository.existsByIdAndUsuarioId(4L, USUARIO_ID)).thenReturn(true);

    assertTrue(propietario.esPersonaHumana(3L, autenticado(USUARIO_ID)));
    assertTrue(propietario.esPersonaJuridica(4L, autenticado(USUARIO_ID)));
  }

  @Test
  @DisplayName("esUsuario compara con el usuario del token")
  void esUsuario() {
    assertTrue(propietario.esUsuario(USUARIO_ID, autenticado(USUARIO_ID)));
    assertFalse(propietario.esUsuario(99L, autenticado(USUARIO_ID)));
  }

  @Test
  @DisplayName("Sin un UsuarioToken como principal nunca es dueño")
  void sinUsuarioToken() {
    Authentication anonimo = new UsernamePasswordAuthenticationToken("anonimo", null, List.of());

    assertFalse(propietario.esUsuario(USUARIO_ID, anonimo));
    assertFalse(propietario.esDeEntidad(1L, anonimo));
    verifyNoInteractions(entidadRepository);
  }

  private Authentication autenticado(Long usuarioId) {
    return new UsernamePasswordAuthenticationToken(new UsuarioToken(usuarioId, "usuario@test.com"), null, List.of());
  }
}
