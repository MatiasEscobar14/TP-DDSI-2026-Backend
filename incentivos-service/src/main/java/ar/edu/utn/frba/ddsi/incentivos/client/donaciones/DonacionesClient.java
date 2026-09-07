package ar.edu.utn.frba.ddsi.incentivos.client.donaciones;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.input.RegistroDonacionInputDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DonacionesClient implements IDonacionesClient{
    private final RestClient restClient;

    public DonacionesClient(RestClient.Builder builder,
                            @Value("${donaciones.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }
    @Override
    public RegistroDonacionInputDTO obtenerRegistroDonacionPorId(Long id) {
        return restClient.get()
                .uri("/donaciones-service/registro-donaciones/{id}", id)
                .retrieve()
                .body(RegistroDonacionInputDTO.class);
    }
}
