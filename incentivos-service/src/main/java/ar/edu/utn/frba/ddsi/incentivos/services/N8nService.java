package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class N8nService {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    public void notificarNuevaInsignia(NotificationInsigniaRequest args) {
        new Thread(() -> {
            try {
                String jsonBody = objectMapper.writeValueAsString(args);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:5678/webhook-test/api/insignias"))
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
