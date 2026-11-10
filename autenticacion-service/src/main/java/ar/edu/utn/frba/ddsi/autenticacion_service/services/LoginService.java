package ar.edu.utn.frba.ddsi.autenticacion_service.services;

import ar.edu.utn.frba.ddsi.autenticacion_service.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.autenticacion_service.exceptions.NotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion_service.exceptions.UsuarioExistenteException;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Permiso;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Rol;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.repositories.UsuariosRepository;
import ar.edu.utn.frba.ddsi.autenticacion_service.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class LoginService {

    private static final Set<Rol> ROLES_REGISTRO_PUBLICO =
            EnumSet.of(Rol.DONANTE_HUMANO, Rol.DONANTE_JURIDICO, Rol.ENTIDAD_BENEFICIARIA,Rol.CHOFER);

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder codificadorContrasenia;
    private final JwtUtil jwtUtil;
    private final String contraseniaMigracionPorDefecto;
    private final String hashContraseniaMigracionPorDefecto;

    public LoginService(
            UsuariosRepository usuariosRepository,
            JwtUtil jwtUtil,
            @Value("${migracion.usuarios.contrasenia:asd123}") String contraseniaMigracionPorDefecto
    ) {
        this.usuariosRepository = usuariosRepository;
        this.jwtUtil = jwtUtil;
        this.codificadorContrasenia = new BCryptPasswordEncoder();
        this.contraseniaMigracionPorDefecto = contraseniaMigracionPorDefecto;
        this.hashContraseniaMigracionPorDefecto = this.codificadorContrasenia.encode(contraseniaMigracionPorDefecto);
    }

    public Usuario autenticarUsuario(String nombreDeUsuario, String contrasenia) {
        if (nombreDeUsuario == null || nombreDeUsuario.trim().isEmpty() ||
            contrasenia == null || contrasenia.trim().isEmpty()) {
            throw new CredencialesInvalidasException("El nombre de usuario y la contrasenia son obligatorios");
        }

        Optional<Usuario> usuarioOpt = usuariosRepository.findByNombreDeUsuario(nombreDeUsuario.trim());

        if (usuarioOpt.isEmpty()) {
            throw new CredencialesInvalidasException("Credenciales invalidas");
        }

        Usuario usuarioEncontrado = usuarioOpt.get();

        if (Boolean.FALSE.equals(usuarioEncontrado.getActivo())) {
            throw new CredencialesInvalidasException("El usuario se encuentra inactivo");
        }

        if (!codificadorContrasenia.matches(contrasenia, usuarioEncontrado.getContrasenia())) {
            throw new CredencialesInvalidasException("Credenciales invalidas");
        }

        return usuarioEncontrado;
    }

    // Registro publico: solo donantes y entidades. Los ADMIN salen del seeder o DB (registrarUsuario sin restriccion)
    public Usuario registrarUsuarioPublico(RegistroUsuarioDTO registroDTO) {
        if (registroDTO.getRol() == null || !ROLES_REGISTRO_PUBLICO.contains(registroDTO.getRol())) {
            throw new IllegalArgumentException("El rol indicado no se puede registrar desde el registro público");
        }
        return registrarUsuario(registroDTO);
    }

    public Usuario registrarUsuario(RegistroUsuarioDTO registroDTO) {
        String nombreUsuarioNormalizado = registroDTO.getNombreDeUsuario().trim();

        if (usuariosRepository.existsByNombreDeUsuario(nombreUsuarioNormalizado)) {
            throw new UsuarioExistenteException("El nombre de usuario ya se encuentra registrado");
        }

        String contraseniaRecibida = registroDTO.getContrasenia();
        String contraseniaHasheada = contraseniaRecibida.equals(this.contraseniaMigracionPorDefecto)
                ? this.hashContraseniaMigracionPorDefecto
                : codificadorContrasenia.encode(contraseniaRecibida);
        Rol rolAsignado = registroDTO.getRol() != null ? registroDTO.getRol() : Rol.DONANTE_HUMANO;

        List<Permiso> permisosIniciales = asignarPermisosPorRol(rolAsignado);

        Usuario nuevoUsuario = Usuario.builder()
                .nombreDeUsuario(nombreUsuarioNormalizado)
                .contrasenia(contraseniaHasheada)
                .rol(rolAsignado)
                .permisos(permisosIniciales)
                .activo(true)
                .build();

        return usuariosRepository.save(nuevoUsuario);
    }

    // Puede eliminarlo un ADMIN o el propio usuario (el front lo usa para deshacer un registro incompleto)
    public void eliminarUsuario(Long id, Authentication authentication) {
        Usuario usuario = usuariosRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario", String.valueOf(id)));

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + Rol.ADMIN.name()));
        if (!esAdmin && !usuario.getNombreDeUsuario().equals(authentication.getName())) {
            throw new AccessDeniedException("No tenés permisos para eliminar este usuario");
        }

        usuariosRepository.delete(usuario);
    }

    public void cambiarContrasenia(String nombreDeUsuario, String contraseniaActual, String nuevaContrasenia) {
        if (nombreDeUsuario == null || nombreDeUsuario.trim().isEmpty()) {
            throw new CredencialesInvalidasException("Usuario no autenticado");
        }
        if (contraseniaActual == null || contraseniaActual.trim().isEmpty() ||
            nuevaContrasenia == null || nuevaContrasenia.trim().isEmpty()) {
            throw new IllegalArgumentException("La contrasenia actual y la nueva contrasenia son obligatorias");
        }

        Usuario usuario = usuariosRepository.findByNombreDeUsuario(nombreDeUsuario.trim())
                .orElseThrow(() -> new NotFoundException("Usuario", nombreDeUsuario));

        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new CredencialesInvalidasException("El usuario se encuentra inactivo");
        }

        if (!codificadorContrasenia.matches(contraseniaActual, usuario.getContrasenia())) {
            throw new CredencialesInvalidasException("La contrasenia actual es incorrecta");
        }

        if (codificadorContrasenia.matches(nuevaContrasenia, usuario.getContrasenia())) {
            throw new IllegalArgumentException("La nueva contrasenia debe ser distinta a la actual");
        }

        usuario.setContrasenia(codificadorContrasenia.encode(nuevaContrasenia));
        usuariosRepository.save(usuario);
    }

    public String generarAccessToken(Usuario usuario) {
        return jwtUtil.generarAccessToken(usuario);
    }

    public String generarRefreshToken(String nombreDeUsuario) {
        return jwtUtil.generarRefreshToken(nombreDeUsuario);
    }

    public String generarAccessTokenPorUsername(String nombreDeUsuario) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByNombreDeUsuario(nombreDeUsuario);

        if (usuarioOpt.isEmpty()) {
            throw new NotFoundException("Usuario", nombreDeUsuario);
        }

        return jwtUtil.generarAccessToken(usuarioOpt.get());
    }

    public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String nombreDeUsuario) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByNombreDeUsuario(nombreDeUsuario);

        if (usuarioOpt.isEmpty()) {
            throw new NotFoundException("Usuario", nombreDeUsuario);
        }

        Usuario usuario = usuarioOpt.get();

        return UserRolesPermissionsDTO.builder()
                .username(usuario.getNombreDeUsuario())
                .rol(usuario.getRol())
                .permisos(usuario.getPermisos())
                .build();
    }

    public List<Permiso> asignarPermisosPorRol(Rol rol) {
        List<Permiso> permisos = new ArrayList<>();

        if (rol == Rol.DONANTE || rol == Rol.DONANTE_HUMANO) {
            permisos.add(Permiso.FILTRAR_DONACIONES_PROPIAS);
            permisos.add(Permiso.VER_ENTIDADES_BENEFICIARIAS);
            permisos.add(Permiso.CONSULTAR_NOTIFICACIONES);
            permisos.add(Permiso.SEGUIR_ENTREGAS_MAPA);
            permisos.add(Permiso.CONSULTAR_INCENTIVOS);
            permisos.add(Permiso.CONSULTAR_MISIONES_E_INSIGNIAS);
        } else if (rol == Rol.DONANTE_JURIDICO) {
            permisos.add(Permiso.FILTRAR_DONACIONES_PROPIAS);
            permisos.add(Permiso.VER_ENTIDADES_BENEFICIARIAS);
            permisos.add(Permiso.CONSULTAR_NOTIFICACIONES);
            permisos.add(Permiso.SEGUIR_ENTREGAS_MAPA);
        } else if (rol == Rol.ENTIDAD_BENEFICIARIA) {
            permisos.add(Permiso.REGISTRAR_NECESIDADES);
            permisos.add(Permiso.VER_DONACIONES_ASIGNADAS);
            permisos.add(Permiso.CONFIRMAR_RECEPCION_DONACION);
            permisos.add(Permiso.CONSULTAR_NOTIFICACIONES);
            permisos.add(Permiso.SEGUIR_ENTREGAS_MAPA);
        } else if (rol == Rol.ADMIN) {
            permisos.add(Permiso.REGISTRAR_DONANTES_EN_DEPOSITO);
            permisos.add(Permiso.REGISTRAR_DONACIONES_EN_DEPOSITO);
            permisos.add(Permiso.ACTUALIZAR_ESTADO_DONACIONES);
            permisos.add(Permiso.ASIGNAR_ENTIDAD_A_DONACION);
            permisos.add(Permiso.ADMINISTRAR_CAMIONES);
            permisos.add(Permiso.VISUALIZAR_RANKINGS);
            permisos.add(Permiso.IMPORTAR_DONANTES_CSV);
            permisos.add(Permiso.FILTRAR_DONACIONES_PROPIAS);
            permisos.add(Permiso.VER_ENTIDADES_BENEFICIARIAS);
            permisos.add(Permiso.CONSULTAR_NOTIFICACIONES);
            permisos.add(Permiso.SEGUIR_ENTREGAS_MAPA);
            permisos.add(Permiso.VER_DONACIONES_ASIGNADAS);
        } else if (rol == Rol.CHOFER) {
            permisos.add(Permiso.INICIAR_RUTA);
            permisos.add(Permiso.SEGUIR_ENTREGAS_MAPA);
            permisos.add(Permiso.CONSULTAR_NOTIFICACIONES);
        }

        return permisos;
    }
}
