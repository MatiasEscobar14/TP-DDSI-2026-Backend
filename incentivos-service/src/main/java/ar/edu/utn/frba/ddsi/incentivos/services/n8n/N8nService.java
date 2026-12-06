package ar.edu.utn.frba.ddsi.incentivos.services.n8n;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class N8nService {

    private final ObjectMapper objectMapper;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    private final String webhookInsigniasUrl;

    public N8nService(ObjectMapper objectMapper,
                      @Value("${n8n.webhook.insignias-url}") String webhookInsigniasUrl) {
        this.objectMapper = objectMapper;
        this.webhookInsigniasUrl = webhookInsigniasUrl;
    }

    public void notificarNuevaInsignia(NotificationInsigniaRequest args) {
        new Thread(() -> {
            try {
                String jsonBody = objectMapper.writeValueAsString(args);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(webhookInsigniasUrl))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(10))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println("Código de estado: " + response.statusCode());
                System.out.println("Respuesta del servidor: " + response.body());
            } catch (Exception e) {
                System.err.println("No se pudo notificar a N8N: " + e.getMessage());
            }
        }).start();
    }

}
