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

/** Usuarios de demostración; los IDs 1..11 son referencias compartidas entre servicios. */
@Slf4j
@Component
@org.springframework.core.annotation.Order(0)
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
            // Flujo 5: Logística referencia a los choferes por nombre de usuario.
            new UsuarioSemilla(12L, "chofer@donatrack.test", Rol.CHOFER),
            new UsuarioSemilla(13L, "chofer2@donatrack.test", Rol.CHOFER),
            new UsuarioSemilla(14L, "f1-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(15L, "f3-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(16L, "f4-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(17L, "f5-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(18L, "f5b-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(19L, "f6-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(20L, "f7-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(21L, "error1-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(22L, "error2-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(23L, "error3-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(24L, "resiliencia-donante@donatrack.test", Rol.DONANTE_HUMANO),
            new UsuarioSemilla(25L, "f2-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(26L, "f4-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(27L, "f4b-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(28L, "f5-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(29L, "f5b-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(30L, "f6-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(31L, "f7-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(32L, "f8-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(33L, "f8b-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(34L, "error2-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(35L, "error3-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(36L, "resiliencia-entidad@donatrack.test", Rol.ENTIDAD_BENEFICIARIA),
            new UsuarioSemilla(37L, "f6-chofer@donatrack.test", Rol.CHOFER),
            new UsuarioSemilla(38L, "error3-chofer@donatrack.test", Rol.CHOFER),
            new UsuarioSemilla(39L, "resiliencia-chofer@donatrack.test", Rol.CHOFER),
            new UsuarioSemilla(40L, "historico-chofer@donatrack.test", Rol.CHOFER)
    );

    private final UsuariosRepository usuariosRepository;
    private final LoginService loginService;

    @Value("${seed.usuarios.contrasenia}")
    private String contrasenia;

    @org.springframework.transaction.annotation.Transactional
    @Override
    public void run(String... args) {
        boolean primeraCarga = usuariosRepository.count() == 0;
        for (UsuarioSemilla semilla : USUARIOS) {
            Usuario usuario = usuariosRepository.findByNombreDeUsuario(semilla.nombreDeUsuario())
                    .orElseGet(() -> loginService.registrarUsuario(
                            new RegistroUsuarioDTO(semilla.nombreDeUsuario(), contrasenia, semilla.rol())));
            if (semilla.idEsperado() != null && !semilla.idEsperado().equals(usuario.getId())) {
                if (primeraCarga) throw new IllegalStateException("IDs de usuarios de demo inesperados: " + semilla.nombreDeUsuario());
                log.warn("Referencia de seeder diferente para {}: esperado {}, actual {}. Se conserva el ID existente",
                        semilla.nombreDeUsuario(), semilla.idEsperado(), usuario.getId());
            }
            if (usuario.getRol() != semilla.rol() || !Boolean.TRUE.equals(usuario.getActivo())) {
                log.warn("Se conserva el rol y la activación existentes de {}", semilla.nombreDeUsuario());
            }
            // Completa permisos incorporados después de la primera carga, sin cambiar contraseñas.
            for (var permiso : loginService.asignarPermisosPorRol(usuario.getRol())) {
                if (!usuario.getPermisos().contains(permiso)) usuario.getPermisos().add(permiso);
            }
            usuariosRepository.save(usuario);
        }
        log.info("Usuarios de prueba verificados: {}", USUARIOS.size());
    }

    private record UsuarioSemilla(Long idEsperado, String nombreDeUsuario, Rol rol) {
    }
}
