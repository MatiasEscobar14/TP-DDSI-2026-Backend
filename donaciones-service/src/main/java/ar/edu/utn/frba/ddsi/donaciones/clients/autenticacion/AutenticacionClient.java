package ar.edu.utn.frba.ddsi.donaciones.clients.autenticacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.input.autenticacion.RegistroUsuarioClientDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.autenticacion.UsuarioRegistradoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AutenticacionClient implements IAutenticacionClient {

    private final RestClient clienteRest;

    public AutenticacionClient(@Value("${service.autenticacion.url}") String urlServicioAutenticacion) {
        this.clienteRest = RestClient.builder()
                .baseUrl(urlServicioAutenticacion)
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
}
