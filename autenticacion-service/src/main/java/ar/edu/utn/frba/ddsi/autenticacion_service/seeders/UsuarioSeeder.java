package ar.edu.utn.frba.ddsi.autenticacion_service.seeders;

import ar.edu.utn.frba.ddsi.autenticacion_service.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Rol;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.repositories.UsuariosRepository;
import ar.edu.utn.frba.ddsi.autenticacion_service.services.LoginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Usuarios de prueba: un administrador y uno por cada persona y entidad de los seeders de donaciones-service.
 * Se crean solo sobre una base vacía y en este orden, porque donaciones-service los vincula por id.
 * Si se agrega un usuario acá, hay que agregarlo también allá.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UsuarioSeeder implements CommandLineRunner {

    private static final List<UsuarioSemilla> USUARIOS = List.of(
            new UsuarioSemilla(1L, "admin@donatrack.test", Rol.ADMIN),
            new UsuarioSemilla(2L, "juan@gmail.com", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(3L, "carlos@gmail.com", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(4L, "contacto@mercadolibre.com", Rol.DONANTE_JURIDICO),
            new UsuarioSemilla(5L, "info@fundacionsolidaria.org", Rol.DONANTE_JURIDICO),
            new UsuarioSemilla(6L, "comedorlospibes@gmail.com", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(7L, "escuelarural12@abc.gob.ar", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(8L, "ccguemes@gmail.com", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(9L, "manosunidas.rosario@gmail.com", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(10L, "hogardelvalle@gmail.com", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(11L, "redsolidarianorte@gmail.com", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(12L,"chofer@donatrack.test",Rol.CHOFER)
    );

    private final UsuariosRepository usuariosRepository;
    private final LoginService loginService;

    @Value("${seed.usuarios.contrasenia}")
    private String contrasenia;

    @Override
    public void run(String... args) {
        if (usuariosRepository.count() > 0) {
            return;
        }

        for (UsuarioSemilla semilla : USUARIOS) {
            Usuario usuario = loginService.registrarUsuario(new RegistroUsuarioDTO(semilla.nombreDeUsuario(), contrasenia, semilla.rol()));
            if (!usuario.getId().equals(semilla.idEsperado())) {
                log.warn("El usuario {} quedó con id {} y donaciones-service lo espera con id {}: recreá la base de autenticación",
                        semilla.nombreDeUsuario(), usuario.getId(), semilla.idEsperado());
            }
        }
        log.info("Usuarios de prueba creados: {}", USUARIOS.size());
    }

    private record UsuarioSemilla(Long idEsperado, String nombreDeUsuario, Rol rol) {
    }
}
