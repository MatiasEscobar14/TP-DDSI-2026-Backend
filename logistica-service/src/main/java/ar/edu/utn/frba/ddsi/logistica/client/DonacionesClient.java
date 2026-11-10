package ar.edu.utn.frba.ddsi.logistica.client;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.RegistroDonacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO;
import org.springframework.core.ParameterizedTypeReference;
import java.util.List;
import java.util.Objects;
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
    @Override
    public List<DonacionPlanificacionDTO> obtenerDonacionesAsignadas() {
        List<DonacionPlanificacionDTO> donaciones = restClient.get()
                .uri(builder -> builder.path("/donaciones-service/donaciones")
                        .queryParam("estado", "ASIGNACION_REALIZADA")
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionPlanificacionDTO>>() {});
        return Objects.requireNonNull(donaciones, "Donaciones devolvió una respuesta sin cuerpo");
    }
}
