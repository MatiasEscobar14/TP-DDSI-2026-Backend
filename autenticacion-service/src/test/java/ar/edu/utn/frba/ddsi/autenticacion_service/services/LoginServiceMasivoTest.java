package ar.edu.utn.frba.ddsi.autenticacion_service.services;

import ar.edu.utn.frba.ddsi.autenticacion_service.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.UsuarioRegistradoMasivoDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Rol;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.repositories.UsuariosRepository;
import ar.edu.utn.frba.ddsi.autenticacion_service.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginServiceMasivoTest {

    @Mock
    private UsuariosRepository usuariosRepository;

    @Mock
    private JwtUtil jwtUtil;

    private LoginService loginService;

    @BeforeEach
    void prepararServicio() {
        loginService = new LoginService(usuariosRepository, jwtUtil, "asd123");
    }

    @Test
    void registraSoloUsuariosNuevosValidosYOmitiendoDuplicadosYAdmin() {
        when(usuariosRepository.findNombresDeUsuarioExistentes(anyCollection()))
                .thenReturn(List.of("existente@mail.com"));

        AtomicLong generadorIds = new AtomicLong(100L);
        when(usuariosRepository.saveAllAndFlush(anyList())).thenAnswer(invocacion -> {
            List<Usuario> usuariosPendientes = invocacion.getArgument(0);
            for (Usuario usuarioActual : usuariosPendientes) {
                usuarioActual.setId(generadorIds.getAndIncrement());
            }
            return usuariosPendientes;
        });

        List<RegistroUsuarioDTO> solicitudes = List.of(
                new RegistroUsuarioDTO("existente@mail.com", "asd123", Rol.DONANTE_HUMANO),
                new RegistroUsuarioDTO("nuevo1@mail.com", "asd123", Rol.DONANTE_HUMANO),
                new RegistroUsuarioDTO("NUEVO1@mail.com", "asd123", Rol.DONANTE_HUMANO),
                new RegistroUsuarioDTO("empresa@mail.com", "asd123", Rol.DONANTE_JURIDICO),
                new RegistroUsuarioDTO("admin2@mail.com", "asd123", Rol.ADMIN)
        );

        List<UsuarioRegistradoMasivoDTO> resultado = loginService.registrarUsuariosMasivo(solicitudes);

        assertEquals(2, resultado.size());
        assertEquals("nuevo1@mail.com", resultado.get(0).nombreDeUsuario());
        assertEquals(Rol.DONANTE_HUMANO, resultado.get(0).rol());
        assertEquals("empresa@mail.com", resultado.get(1).nombreDeUsuario());
        assertEquals(Rol.DONANTE_JURIDICO, resultado.get(1).rol());
    }

    @Test
    void listaVaciaDevuelveVacio() {
        assertTrue(loginService.registrarUsuariosMasivo(List.of()).isEmpty());
    }
}
