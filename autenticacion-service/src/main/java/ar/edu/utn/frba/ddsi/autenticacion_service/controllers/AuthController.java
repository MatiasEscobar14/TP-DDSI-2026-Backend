package ar.edu.utn.frba.ddsi.autenticacion_service.controllers;

import ar.edu.utn.frba.ddsi.autenticacion_service.dto.AuthResponseDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.CambioContraseniaDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.RegistroUsuarioDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.TokenResponse;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.UserRolesPermissionsDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.dto.UsuarioRegistradoMasivoDTO;
import ar.edu.utn.frba.ddsi.autenticacion_service.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.autenticacion_service.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion_service.services.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion_service.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginService loginService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> iniciarSesion(@RequestBody LoginRequest peticionLogin) {
        String nombreDeUsuario = peticionLogin.getNombreDeUsuario();
        String contrasenia = peticionLogin.getContrasenia();

        if (nombreDeUsuario == null || contrasenia == null) {
            return ResponseEntity.badRequest().build();
        }

        Usuario usuarioAutenticado = loginService.autenticarUsuario(nombreDeUsuario, contrasenia);

        String accessToken = loginService.generarAccessToken(usuarioAutenticado);
        String refreshToken = loginService.generarRefreshToken(usuarioAutenticado.getNombreDeUsuario());

        AuthResponseDTO respuestaAutenticacion = AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tipoToken("Bearer")
                .usuarioId(usuarioAutenticado.getId())
                .nombreDeUsuario(usuarioAutenticado.getNombreDeUsuario())
                .rol(usuarioAutenticado.getRol())
                .build();

        return ResponseEntity.ok(respuestaAutenticacion);
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponseDTO> registrarUsuario(@RequestBody RegistroUsuarioDTO registroDTO) {
        if (registroDTO.getNombreDeUsuario() == null || registroDTO.getNombreDeUsuario().trim().isEmpty() ||
            registroDTO.getContrasenia() == null || registroDTO.getContrasenia().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Usuario usuarioCreado = loginService.registrarUsuarioPublico(registroDTO);

        String accessToken = loginService.generarAccessToken(usuarioCreado);
        String refreshToken = loginService.generarRefreshToken(usuarioCreado.getNombreDeUsuario());

        AuthResponseDTO respuestaAutenticacion = AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tipoToken("Bearer")
                .usuarioId(usuarioCreado.getId())
                .nombreDeUsuario(usuarioCreado.getNombreDeUsuario())
                .rol(usuarioCreado.getRol())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(respuestaAutenticacion);
    }

    @PostMapping("/registro-masivo")
    public ResponseEntity<List<UsuarioRegistradoMasivoDTO>> registrarUsuariosMasivo(
            @RequestBody List<RegistroUsuarioDTO> solicitudes) {
        if (solicitudes == null) {
            return ResponseEntity.badRequest().build();
        }

        List<UsuarioRegistradoMasivoDTO> usuariosCreados = loginService.registrarUsuariosMasivo(solicitudes);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosCreados);
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id, Authentication authentication) {
        loginService.eliminarUsuario(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/contrasenia")
    public ResponseEntity<Void> cambiarContrasenia(@RequestBody CambioContraseniaDTO cambioContraseniaDTO,
                                                   Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        loginService.cambiarContrasenia(
                authentication.getName(),
                cambioContraseniaDTO.getContraseniaActual(),
                cambioContraseniaDTO.getNuevaContrasenia()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refrescarToken(@RequestBody RefreshRequest peticionRefresh) {
        if (peticionRefresh.getRefreshToken() == null || peticionRefresh.getRefreshToken().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Claims claims = jwtUtil.parsearClaims(peticionRefresh.getRefreshToken());

            if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
                throw new CredencialesInvalidasException("El token proporcionado no es un refresh token valido");
            }

            String nombreUsuario = claims.getSubject();
            String nuevoAccessToken = loginService.generarAccessTokenPorUsername(nombreUsuario);
            TokenResponse respuestaTokens = new TokenResponse(nuevoAccessToken, peticionRefresh.getRefreshToken());

            return ResponseEntity.ok(respuestaTokens);
        } catch (Exception excepcion) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/user/roles-permisos")
    public ResponseEntity<UserRolesPermissionsDTO> obtenerRolesYPermisos(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String nombreUsuario = authentication.getName();
        UserRolesPermissionsDTO respuestaRolesPermisos = loginService.obtenerRolesYPermisosUsuario(nombreUsuario);
        return ResponseEntity.ok(respuestaRolesPermisos);
    }

    @GetMapping("/validar")
    public ResponseEntity<Map<String, Object>> validarToken(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(Map.of(
                "valido", true,
                "usuario", authentication.getName(),
                "authorities", authentication.getAuthorities()
        ));
    }
}
