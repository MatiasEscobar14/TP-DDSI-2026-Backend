package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;

import org.springframework.web.client.RestClient;

@Service
public class N8nService {
    private final RestClient apiExternaRestClient;

    public N8nService(RestClient apiExternaRestClient) {
        this.apiExternaRestClient = apiExternaRestClient;
    }

    @Autowired
    private RestClient  restClient;

    public void notificarNuevaInsignia(NotificationInsigniaRequest request) {
        apiExternaRestClient.post()
                .uri("/webhook-test/api/insignias") // Ruta del endpoint (://ejemplo.com)
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    throw new RuntimeException("Error al consumir la API: " + res.getStatusCode());
                })
                .body(String.class);
    }
}

