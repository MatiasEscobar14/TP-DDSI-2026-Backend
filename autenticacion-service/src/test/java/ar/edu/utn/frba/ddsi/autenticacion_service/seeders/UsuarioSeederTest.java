package ar.edu.utn.frba.ddsi.autenticacion_service.seeders;

import ar.edu.utn.frba.ddsi.autenticacion_service.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.*;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.repositories.UsuariosRepository;
import ar.edu.utn.frba.ddsi.autenticacion_service.services.LoginService;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioSeederTest {
    @Test void completaUsuariosYPermisosSinDuplicarNiCambiarCredenciales() {
        var repo = mock(UsuariosRepository.class);
        var login = mock(LoginService.class);
        var usuarios = new LinkedHashMap<String, Usuario>();
        when(repo.findByNombreDeUsuario(anyString())).thenAnswer(i -> Optional.ofNullable(usuarios.get(i.getArgument(0))));
        when(login.registrarUsuario(any())).thenAnswer(i -> {
            RegistroUsuarioDTO dto = i.getArgument(0);
            var u = Usuario.builder().id((long) usuarios.size() + 1).nombreDeUsuario(dto.getNombreDeUsuario())
                    .rol(dto.getRol()).contrasenia("sin cambios").build();
            usuarios.put(u.getNombreDeUsuario(), u); return u;
        });
        when(login.asignarPermisosPorRol(any())).thenReturn(List.of(Permiso.CONSULTAR_NOTIFICACIONES));
        var seeder = new UsuarioSeeder(repo, login);
        seeder.run();
        usuarios.remove("chofer2@donatrack.test");
        seeder.run(); seeder.run();
        assertEquals(13, usuarios.size());
        assertEquals(2L, usuarios.get("juan@gmail.com").getId());
        assertEquals(Rol.CHOFER, usuarios.get("chofer2@donatrack.test").getRol());
        usuarios.values().forEach(u -> {
            assertEquals("sin cambios", u.getContrasenia());
            assertEquals(List.of(Permiso.CONSULTAR_NOTIFICACIONES), u.getPermisos());
        });
        verify(login, times(14)).registrarUsuario(any());
        usuarios.get("juan@gmail.com").setId(100L);
        assertDoesNotThrow(() -> seeder.run());
        assertEquals(100L, usuarios.get("juan@gmail.com").getId());
    }
}

