package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.BienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.EntidadBeneficiaria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DonacionesEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DonacionesEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKeyInactividadDonante;
    private final String routingKeyAsignacionEntidad;
    private final String routingKeyAsignacionDonante;
    private final String routingKeyDonacionRegistrada;

    public DonacionesEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${donaciones.exchange.eventos}") String exchange,
            @Value("${donaciones.routing-keys.inactividad-donante}") String routingKeyInactividadDonante,
            @Value("${donaciones.routing-keys.asignacion-entidad}") String routingKeyAsignacionEntidad,
            @Value("${donaciones.routing-keys.asignacion-donante}") String routingKeyAsignacionDonante,
            @Value("${donaciones.routing-keys.donacion-registrada}") String routingKeyDonacionRegistrada
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyInactividadDonante = routingKeyInactividadDonante;
        this.routingKeyAsignacionEntidad = routingKeyAsignacionEntidad;
        this.routingKeyAsignacionDonante = routingKeyAsignacionDonante;
        this.routingKeyDonacionRegistrada = routingKeyDonacionRegistrada;
    }

    public void publicarInactividadDonante(String nombre, List<Contacto> contactos) {
        DonanteEvent donanteEvent = new DonanteEvent(nombre, mapearAContactoEvents(contactos));
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyInactividadDonante, donanteEvent);
            log.info("Evento InactividadDonante publicado: donante={}", nombre);
        } catch (AmqpException ex) {
            log.error("Error publicando InactividadDonante para donante={}: {}", nombre, ex.getMessage(), ex);
        }
    }

    public void publicarDonacionAsignada(Donacion donacion, EntidadBeneficiaria entidad) {
        EntidadEvent entidadEvent = new EntidadEvent(
                entidad.getRazonSocial(),
                mapearAContactoEvents(entidad.getContactosRepresentantes())
        );
        DonacionEvent donacionEvent = new DonacionEvent(
                donacion.getSubCategoria().getNombre(),
                donacion.getDescripcion()
        );

        AsignacionEntidadEvent asignacionEntidadEvent = new AsignacionEntidadEvent(entidadEvent, donacionEvent);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyAsignacionEntidad, asignacionEntidadEvent);
            log.info("Evento AsignacionEntidad publicado: entidad={}", entidad.getRazonSocial());
        } catch (AmqpException ex) {
            log.error("Error publicando AsignacionEntidad: {}", ex.getMessage(), ex);
        }

        String nombreDonante;
        List<Contacto> contactosDonante;
        if (donacion.getDonanteHumano() != null) {
            nombreDonante = donacion.getDonanteHumano().getNombre() + " " + donacion.getDonanteHumano().getApellido();
            contactosDonante = donacion.getDonanteHumano().getContactos();
        } else {
            nombreDonante = donacion.getDonanteJuridico().getRazonSocial();
            contactosDonante = donacion.getDonanteJuridico().getContactos();
        }

        DonanteEvent donanteEvent = new DonanteEvent(nombreDonante, mapearAContactoEvents(contactosDonante));
        AsignacionDonanteEvent asignacionDonanteEvent = new AsignacionDonanteEvent(donanteEvent, donacionEvent);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyAsignacionDonante, asignacionDonanteEvent);
            log.info("Evento AsignacionDonante publicado: donante={}", nombreDonante);
        } catch (AmqpException ex) {
            log.error("Error publicando AsignacionDonante para donante={}: {}", nombreDonante, ex.getMessage(), ex);
        }
    }

    public void publicarDonacionCreada(Donacion donacion) {
        Long donanteId = obtenerDonanteId(donacion);
        List<BienDTO> bienes = mapearBienes(donacion.getBienes());

        DonacionRegistradaDTO dto = new DonacionRegistradaDTO(
                donacion.getId(),
                donanteId,
                donacion.getFechaCreacion().toLocalDate(),
                donacion.getBienes().size(),
                donacion.getSubCategoria().getCategoria().getId(),
                bienes,
                donacion.getEntidadAsignada().getId(),
                donacion.getEstado().name()
                );

        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyDonacionRegistrada, dto);
            log.info("Evento Donacion Registrada publicado: donacion={}", dto.donacionId());
        } catch (AmqpException ex) {
            log.error("Error publicando Donacion Registrada para donacion={}: {}", dto.donacionId(), ex.getMessage(), ex);
        }
    }

    private Long obtenerDonanteId(Donacion donacion) {
        if (donacion.getDonanteJuridico() != null) {
            return donacion.getDonanteJuridico().getId();
        }
        if (donacion.getDonanteHumano() != null) {
            return donacion.getDonanteHumano().getId();
        }
        throw new IllegalStateException("La donación no tiene un donante asociado");
    }

    private List<ContactoEvent> mapearAContactoEvents(List<Contacto> contactos) {
        return contactos.stream()
                .map(c -> new ContactoEvent(c.getTipoContacto().toString(), c.getDetalle(), c.getEsPredeterminado()))
                .collect(Collectors.toList());
    }

    private BienDTO mapearBien(Bien bien) {
        return new BienDTO(
                bien.getId(),
                bien.getDescripcion(),
                bien.getSubCategoria().getNombre(),
                bien.getSubCategoria().getCategoria().getNombre(),
                bien.getEstaUsado(),
                bien.getFechaVencimiento(),
                bien.getUnidad().name(),
                bien.getCantidad()
        );
    }

    private List<BienDTO> mapearBienes(List<Bien> bienes) {
        return bienes.stream()
                .map(this::mapearBien)
                .toList();
    }
}
