package ar.edu.utn.frba.ddsi.donaciones.models.entities.observers;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.AsignacionDonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.AsignacionEntidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadResponse;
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

            DonanteResponse donanteResponse = new DonanteResponse(donante.getNombre() + donante.getApellido(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());

            restClient.post()
                    .uri("/notificaciones-service/eventos/inactividadDonante")
                    .body(donanteResponse)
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

            DonanteResponse donanteResponse = new DonanteResponse(donante.getRazonSocial(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());

            restClient.post()
                    .uri("/notificaciones-service/eventos/inactividadDonante")
                    .body(donanteResponse)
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

            EntidadResponse entidadResponse = new EntidadResponse(entidad.getRazonSocial(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());
            DonacionResponse donacionResponse = new DonacionResponse(donacion.getSubCategoria().getNombre(), donacion.getDescripcion());

            AsignacionEntidadResponse asignacionEntidadResponse = new AsignacionEntidadResponse(entidadResponse, donacionResponse);


            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionEntidad")
                    .body(asignacionEntidadResponse)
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

            DonanteResponse donanteResponse = new DonanteResponse(donante.getNombre() + donante.getApellido(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());
            DonacionResponse donacionResponse = new DonacionResponse(donacion.getSubCategoria().getNombre(), donacion.getDescripcion());

            AsignacionDonanteResponse asignacionDonanteResponse = new AsignacionDonanteResponse(donanteResponse, donacionResponse);

            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionDonante")
                    .body(asignacionDonanteResponse)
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

            DonanteResponse donanteResponse = new DonanteResponse(donante.getRazonSocial(), contactoPredeterminado.getTipoContacto().toString(), contactoPredeterminado.getDetalle());
            DonacionResponse donacionResponse = new DonacionResponse(donacion.getSubCategoria().getNombre(), donacion.getDescripcion());

            AsignacionDonanteResponse asignacionDonanteResponse = new AsignacionDonanteResponse(donanteResponse, donacionResponse);

            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionDonante")
                    .body(asignacionDonanteResponse)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            System.err.println("No se pudo enviar la notificación: " + e.getMessage());
        }
    }
}
