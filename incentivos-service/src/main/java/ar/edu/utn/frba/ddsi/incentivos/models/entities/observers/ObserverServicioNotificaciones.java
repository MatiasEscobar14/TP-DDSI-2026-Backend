package ar.edu.utn.frba.ddsi.incentivos.models.entities.observers;

import ar.edu.utn.frba.ddsi.incentivos.dto.output.CambioCategoriaResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.CumplimientoMisionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.output.DonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;


@Component
public class ObserverServicioNotificaciones implements IObserver {

    private final RestClient restClient;

    public ObserverServicioNotificaciones(@Value("${service.notificaciones.url}") String url) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    @Override
    public void serNotificadoPorCumplimientoMision(Donante donante, String mision) {
        try {
            Contacto contactoPredeterminado = donante.getContactos()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            DonanteResponse donanteResponse = new DonanteResponse(donante.getNombre(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());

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
            Contacto contactoPredeterminado = donante.getContactos()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            DonanteResponse donanteResponse = new DonanteResponse(donante.getNombre(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());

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
