package ar.edu.utn.frba.ddsi.logistica.models.entites.adapters;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.DeliveryDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.PlanRouteDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.TruckDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


import java.util.List;
@Component
public class AdaptadoGenerador {

    @Value("${app.webhook.client-secret}")
    private String clientSecret;
    @Value("${app.webhook.apiExterna}")
    private String apiExterna;
    @Value("${app.webhook.api-key}")
    private String apiKey;

    public void generarRuta(List<Camion> camiones, List<Donacion> donaciones) {

        // 1. Mapear a los datos que la API externa realmente necesita
        PlanRouteDTO payload = mapearAExterno(camiones, donaciones);

        RestTemplate restTemplate = new RestTemplate();


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("client-secret", clientSecret);
        headers.set("api-key", apiKey);
        
        HttpEntity<PlanRouteDTO> request = new HttpEntity<>(payload, headers);

        // 4. Enviar la petición POST al servicio externo
        restTemplate.postForEntity(apiExterna, request, Void.class);
    }

    private PlanRouteDTO mapearAExterno(List<Camion> camiones, List<Donacion> donaciones) {
        // 1. Mapeamos tus Camiones internos a TruckDto (el formato externo)
        List<TruckDTO> truckDtos = camiones.stream().map(c ->
                new TruckDTO(
                        c.getPatente(),
                        c.getCapacidadCarga().doubleValue(),
                        c.getCapacidadVolumen().doubleValue()
                )
        ).toList();
        
        // 2. Mapeamos tus Donaciones a DeliveryDto (el formato externo)
        List<DeliveryDTO> deliveryDtos = donaciones.stream().map(d ->
                new DeliveryDTO(
                        String.valueOf(d.getIdDonacion()),
                        Double.valueOf(d.getEntidadDestino().getUbicacion().getLatitud()),
                        Double.valueOf(d.getEntidadDestino().getUbicacion().getLongitud()),
                        d.getEntidadDestino().getUbicacion().getDireccion(),
                        d.calcularPesoTotalKg(),
                        0.0  // Volumen pendiente para más adelante
                )
        ).toList();


        return new PlanRouteDTO(
                "req-" + System.currentTimeMillis(),
                null,
                null,
                deliveryDtos,
                truckDtos
        );
    }

}
