package ar.edu.utn.frba.ddsi.logistica.client;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.Objects;

@Component
public class PlanificadorExternoClient {
    private final RestClient client;
    private final String url;
    private final String apiKey;

    public PlanificadorExternoClient(RestClient.Builder builder,
            @Value("${app.webhook.apiExterna}") String url,
            @Value("${app.webhook.api-key}") String apiKey) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.client = builder.clone().requestFactory(factory).build();
        this.url = url.trim();
        this.apiKey = apiKey;
    }

    public void validarConfiguracion() {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("Configurar PLANIFICADOR_API_KEY");
    }

    public PlanRouteResponseDTO solicitar(PlanRouteDTO solicitud) {
        validarConfiguracion();
        return Objects.requireNonNull(client.post().uri(url)
                .headers(h -> h.setBearerAuth(apiKey)).body(solicitud)
                .retrieve().body(PlanRouteResponseDTO.class), "Respuesta vacía del planificador");
    }

    public PlanRouteResponseDTO consultar(String requestId) {
        return Objects.requireNonNull(client.get().uri(url + "/" + requestId)
                .headers(h -> h.setBearerAuth(apiKey))
                .retrieve().body(PlanRouteResponseDTO.class), "Respuesta vacía del planificador");
    }
}
