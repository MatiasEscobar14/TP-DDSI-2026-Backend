package ar.edu.utn.frba.ddsi.incentivos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient apiExternaRestClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:5678/webhook-test")
                .build();
    }
}
