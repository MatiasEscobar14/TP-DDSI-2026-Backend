package ar.edu.utn.frba.ddsi.incentivos.models.entities.observers;

import ar.edu.utn.frba.ddsi.incentivos.dto.output.CambioCategoriaResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.CumplimientoMisionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.ContactoResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;


@Component
public class ObserverServicioNotificaciones implements IObserver {

    private final RestClient restClient;

    public ObserverServicioNotificaciones(@Value("${service.notificaciones.url}") String url) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    private List<ContactoResponse> mapearContactos(List<Contacto> contactos) {
        return contactos.stream()
                .map(c -> new ContactoResponse(c.getTipoContacto().toString(), c.getDetalle(), c.getEsPredeterminado()))
                .collect(Collectors.toList());
    }

    @Override
    public void serNotificadoPorCumplimientoMision(Donante donante, String mision) {
        try {
            DonanteResponse donanteResponse = new DonanteResponse(
                    donante.getNombre(),
                    mapearContactos(donante.getContactos())
            );

            CumplimientoMisionResponse cumplimientoMisionResponse = new CumplimientoMisionResponse(donanteResponse, mision);

            restClient.post()
                    .uri("/notificaciones-service/eventos/cumplimientoMision")
                    .body(cumplimientoMisionResponse)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }
    }

    @Override
    public void serNotificadoPorCambioCategoria(Donante donante, String categoria) {
        try {
            DonanteResponse donanteResponse = new DonanteResponse(
                    donante.getNombre(),
                    mapearContactos(donante.getContactos())
            );

            CambioCategoriaResponse cambioCategoriaResponse = new CambioCategoriaResponse(donanteResponse, categoria);

            restClient.post()
                    .uri("/notificaciones-service/eventos/cambioCategoria")
                    .body(cambioCategoriaResponse)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }
    }
}
