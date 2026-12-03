package ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Component
public class AutenticacionClient implements IAutenticacionClient {

    private static final ParameterizedTypeReference<List<UsuarioRegistradoDTO>> LISTA_USUARIOS_REGISTRADOS =
            new ParameterizedTypeReference<>() {};

    private final RestClient clienteRest;

    public AutenticacionClient(@Value("${service.autenticacion.url}") String urlServicioAutenticacion) {
        SimpleClientHttpRequestFactory fabricaSolicitudes = new SimpleClientHttpRequestFactory();
        fabricaSolicitudes.setConnectTimeout(Duration.ofSeconds(5));
        fabricaSolicitudes.setReadTimeout(Duration.ofSeconds(60));
        this.clienteRest = RestClient.builder()
                .baseUrl(urlServicioAutenticacion)
                .requestFactory(fabricaSolicitudes)
                .build();
    }

    @Override
    public UsuarioRegistradoDTO registrarUsuario(RegistroUsuarioClientDTO solicitudRegistro) {
        return this.clienteRest.post()
                .uri("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitudRegistro)
                .retrieve()
                .body(UsuarioRegistradoDTO.class);
    }

    @Override
    public List<UsuarioRegistradoDTO> registrarUsuariosMasivo(List<RegistroUsuarioClientDTO> solicitudesRegistro) {
        if (solicitudesRegistro == null || solicitudesRegistro.isEmpty()) {
            return List.of();
        }
        List<UsuarioRegistradoDTO> usuariosRegistrados = this.clienteRest.post()
                .uri("/api/auth/registro-masivo")
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitudesRegistro)
                .retrieve()
                .body(LISTA_USUARIOS_REGISTRADOS);
        return usuariosRegistrados != null ? usuariosRegistrados : List.of();
    }
}
