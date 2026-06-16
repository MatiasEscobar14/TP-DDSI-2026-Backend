package ar.edu.utn.frba.ddsi.donaciones.listeners;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.AsignacionDonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.AsignacionEntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.ContactoRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonanteRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.EntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionAsignadaEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.InactividadDonanteEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DonacionesEventListener {

    private final RestClient restClient;

    public DonacionesEventListener(@Value("${service.notificaciones.url}") String url) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    private List<ContactoRequest> mapearContactos(List<Contacto> contactos) {
        return contactos.stream()
                .map(c -> new ContactoRequest(c.getTipoContacto().toString(), c.getDetalle(), c.getEsPredeterminado()))
                .collect(Collectors.toList());
    }

    @EventListener
    public void handleInactividadDonante(InactividadDonanteEvent event) {
        try {
            DonanteRequest donanteRequest = new DonanteRequest(
                    event.getNombre(),
                    mapearContactos(event.getContactos())
            );

            restClient.post()
                    .uri("/notificaciones-service/eventos/inactividadDonante")
                    .body(donanteRequest)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            System.err.println("Error al enviar notificacion de inactividad: " + e.getMessage());
        }
    }

    @EventListener
    public void handleDonacionAsignada(DonacionAsignadaEvent event) {
        try {
            Donacion donacion = event.getDonacion();
            EntidadBeneficiaria entidad = event.getEntidadAsignada();

            EntidadRequest entidadRequest = new EntidadRequest(
                    entidad.getRazonSocial(),
                    mapearContactos(entidad.getContactosRepresentantes())
            );
            DonacionRequest donacionRequest = new DonacionRequest(
                    donacion.getSubCategoria().getNombre(),
                    donacion.getDescripcion()
            );

            AsignacionEntidadRequest asignacionEntidadRequest = new AsignacionEntidadRequest(entidadRequest, donacionRequest);

            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionEntidad")
                    .body(asignacionEntidadRequest)
                    .retrieve()
                    .toBodilessEntity();

            String nombreDonante;
            List<Contacto> contactosDonante;

            if (donacion.getDonanteHumano() != null) {
                nombreDonante = donacion.getDonanteHumano().getNombre() + " " + donacion.getDonanteHumano().getApellido();
                contactosDonante = donacion.getDonanteHumano().getContactos();
            } else {
                nombreDonante = donacion.getDonanteJuridico().getRazonSocial();
                contactosDonante = donacion.getDonanteJuridico().getContactos();
            }

            DonanteRequest donanteRequest = new DonanteRequest(
                    nombreDonante,
                    mapearContactos(contactosDonante)
            );

            AsignacionDonanteRequest asignacionDonanteRequest = new AsignacionDonanteRequest(donanteRequest, donacionRequest);

            restClient.post()
                    .uri("/notificaciones-service/eventos/asignacionDonante")
                    .body(asignacionDonanteRequest)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            System.err.println("Error al enviar notificacion de asignacion: " + e.getMessage());
        }
    }
}
