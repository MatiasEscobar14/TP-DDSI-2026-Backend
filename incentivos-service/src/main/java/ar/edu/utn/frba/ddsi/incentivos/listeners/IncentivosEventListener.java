package ar.edu.utn.frba.ddsi.incentivos.listeners;

import ar.edu.utn.frba.ddsi.incentivos.dto.output.CambioCategoriaRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.ContactoRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.CumplimientoMisionRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.DonanteRequest;
import ar.edu.utn.frba.ddsi.incentivos.events.CambioCategoriaEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.CumplimientoMisionEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class IncentivosEventListener {

    private final RestClient restClient;

    public IncentivosEventListener(@Value("${service.notificaciones.url}") String url) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    private List<ContactoRequest> mapearContactos(List<Contacto> contactos) {
        return contactos.stream()
                .map(c -> new ContactoRequest(c.getTipoContacto().toString(), c.getDetalle(), c.getEsPredeterminado()))
                .collect(Collectors.toList());
    }

    @EventListener
    public void handleCumplimientoMision(CumplimientoMisionEvent event) {
        try {
            Donante donante = event.getDonante();
            DonanteRequest donanteRequest = new DonanteRequest(
                    donante.getNombre(),
                    mapearContactos(donante.getContactos())
            );

            CumplimientoMisionRequest cumplimientoMisionRequest = new CumplimientoMisionRequest(donanteRequest, event.getMision());

            restClient.post()
                    .uri("/notificaciones-service/eventos/cumplimientoMision")
                    .body(cumplimientoMisionRequest)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            System.err.println("Error al enviar notificacion de mision cumplida: " + e.getMessage());
        }
    }

    @EventListener
    public void handleCambioCategoria(CambioCategoriaEvent event) {
        try {
            Donante donante = event.getDonante();
            DonanteRequest donanteRequest = new DonanteRequest(
                    donante.getNombre(),
                    mapearContactos(donante.getContactos())
            );

            CambioCategoriaRequest cambioCategoriaRequest = new CambioCategoriaRequest(donanteRequest, event.getCategoria());

            restClient.post()
                    .uri("/notificaciones-service/eventos/cambioCategoria")
                    .body(cambioCategoriaRequest)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            System.err.println("Error al enviar notificacion de cambio de categoria: " + e.getMessage());
        }
    }
}
