package ar.edu.utn.frba.ddsi.donaciones.models.entities.observers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.AsignacionDonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.AsignacionEntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ObserverServicioNotificaciones implements  IObserver {

    private final RestClient restClient;

    public ObserverServicioNotificaciones(@Value("${service.notificaciones.url}") String url) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    @Override
    public void serNotificadoPorInactividad(PersonaHumana donante) {

        try {
            Contacto contactoPredeterminado = donante.getContactos()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            DonanteRequest donanteRequest = new DonanteRequest(donante.getNombre() + donante.getApellido(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());

            restClient.post()
                    .uri("/notificaciones-service/eventos/inactividadDonante")
                    .body(donanteRequest)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }

    }


    @Override
    public void serNotificadoPorInactividad(PersonaJuridica donante) {

        try {
            Contacto contactoPredeterminado = donante.getContactos()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            DonanteRequest donanteRequest = new DonanteRequest(donante.getRazonSocial(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());

            restClient.post()
                    .uri("/notificaciones-service/eventos/inactividadDonante")
                    .body(donanteRequest)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }
    }

    @Override
    public void serNotificadoPorAsignacion(EntidadBeneficiaria entidad, Donacion donacion) {

        try {
            Contacto contactoPredeterminado = entidad.getContactosRepresentantes()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            EntidadRequest entidadRequest = new EntidadRequest(entidad.getRazonSocial(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());
            DonacionRequest donacionRequest = new DonacionRequest(donacion.getSubCategoria().getNombre(), donacion.getDescripcion());

            AsignacionEntidadRequest asignacionEntidadRequest = new AsignacionEntidadRequest(entidadRequest, donacionRequest);


            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionEntidad")
                    .body(asignacionEntidadRequest)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }

    }

    @Override
    public void serNotificadoPorAsignacion(PersonaHumana donante, Donacion donacion) {
        try {
            Contacto contactoPredeterminado = donante.getContactos()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            DonanteRequest donanteRequest = new DonanteRequest(donante.getNombre() + donante.getApellido(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());
            DonacionRequest donacionRequest = new DonacionRequest(donacion.getSubCategoria().getNombre(), donacion.getDescripcion());

            AsignacionDonanteRequest asignacionDonanteRequest = new AsignacionDonanteRequest(donanteRequest, donacionRequest);

            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionDonante")
                    .body(asignacionDonanteRequest)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }
    }

    @Override
    public void serNotificadoPorAsignacion(PersonaJuridica donante, Donacion donacion) {
        try {
            Contacto contactoPredeterminado = donante.getContactos()
                    .stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEsPredeterminado()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No se encontro contacto predeterminado"));

            DonanteRequest donanteRequest = new DonanteRequest(donante.getRazonSocial(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());
            DonacionRequest donacionRequest = new DonacionRequest(donacion.getSubCategoria().getNombre(), donacion.getDescripcion());

            AsignacionDonanteRequest asignacionDonanteRequest = new AsignacionDonanteRequest(donanteRequest, donacionRequest);

            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionDonante")
                    .body(asignacionDonanteRequest)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }
    }
}
