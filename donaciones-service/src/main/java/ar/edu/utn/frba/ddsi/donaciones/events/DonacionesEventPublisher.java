package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.BienDTO;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Recover;
import org.springframework.stereotype.Component;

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
    private final String routingKeyCambioEstadoDonacion;
    private final ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository donaciones;
    private final ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IRegistroDonacionRepository registros;
    private final String routingKeyBienvenidaDonante;
    private final EventPublisher eventsPublisher;

    public DonacionesEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${donaciones.exchange.eventos}") String exchange,
            @Value("${donaciones.routing-keys.inactividad-donante}") String routingKeyInactividadDonante,
            @Value("${donaciones.routing-keys.asignacion-entidad}") String routingKeyAsignacionEntidad,
            @Value("${donaciones.routing-keys.asignacion-donante}") String routingKeyAsignacionDonante,
            @Value("${donaciones.routing-keys.donacion-cambio-estado}") String routingKeyCambioEstadoDonacion,
            @Value("${donaciones.routing-keys.bienvenida-donante}") String routingKeyBienvenidaDonante,
            EventPublisher eventsPublisher,
            ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository donaciones,
            ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IRegistroDonacionRepository registros
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKeyInactividadDonante = routingKeyInactividadDonante;
        this.routingKeyAsignacionEntidad = routingKeyAsignacionEntidad;
        this.routingKeyAsignacionDonante = routingKeyAsignacionDonante;
        this.routingKeyCambioEstadoDonacion = routingKeyCambioEstadoDonacion;
        this.routingKeyBienvenidaDonante = routingKeyBienvenidaDonante;
        this.eventsPublisher = eventsPublisher;
        this.donaciones = donaciones; this.registros = registros;
    }

    public void publicarBienvenidaDonante(
            String nombreDonante,
            List<Contacto> contactosDonante,
            Long usuarioIdDonante,
            String nombreDeUsuario,
            String contraseniaPorDefecto
    ) {
        DonanteEvent eventoDonante = new DonanteEvent(
                nombreDonante,
                mapearAContactoEvents(contactosDonante),
                usuarioIdDonante
        );
        BienvenidaDonanteEvent eventoBienvenida = new BienvenidaDonanteEvent(
                eventoDonante,
                nombreDeUsuario,
                contraseniaPorDefecto
        );
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyBienvenidaDonante, eventoBienvenida);
            log.debug("Evento BienvenidaDonante publicado: donante={}", nombreDonante);
        } catch (AmqpException ex) {
            log.error("Error publicando BienvenidaDonante para donante={}: {}", nombreDonante, ex.getMessage(), ex);
        }
    }

    public void publicarInactividadDonante(String nombre, List<Contacto> contactos, Long usuarioId) {
        DonanteEvent donanteEvent = new DonanteEvent(nombre, mapearAContactoEvents(contactos), usuarioId);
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
                mapearAContactoEvents(entidad.getContactosRepresentantes()),
                entidad.getUsuarioId()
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
        Long usuarioIdDonante;
        if (donacion.getDonanteHumano() != null) {
            nombreDonante = donacion.getDonanteHumano().getNombreCompleto();
            contactosDonante = donacion.getDonanteHumano().getContactos();
            usuarioIdDonante = donacion.getDonanteHumano().getUsuarioId();
        } else {
            nombreDonante = donacion.getDonanteJuridico().getRazonSocial();
            contactosDonante = donacion.getDonanteJuridico().getContactos();
            usuarioIdDonante = donacion.getDonanteJuridico().getUsuarioId();
        }

        DonanteEvent donanteEvent = new DonanteEvent(nombreDonante, mapearAContactoEvents(contactosDonante), usuarioIdDonante);
        AsignacionDonanteEvent asignacionDonanteEvent = new AsignacionDonanteEvent(donanteEvent, donacionEvent);
        try {
            rabbitTemplate.convertAndSend(exchange, routingKeyAsignacionDonante, asignacionDonanteEvent);
            log.info("Evento AsignacionDonante publicado: donante={}", nombreDonante);
        } catch (AmqpException ex) {
            log.error("Error publicando AsignacionDonante para donante={}: {}", nombreDonante, ex.getMessage(), ex);
        }
    }

    public void publicarCambioEstadoDonacion(CambioEstadoDonacionEvent event) {
        if (event.donacionId() != null) {
            Donacion d = donaciones.findById(event.donacionId()).orElseThrow();
            var fechaEntrega = d.getHistorialEstados().stream()
                    .filter(h -> h.getEstadoNuevo() == ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion.ENTREGADA)
                    .map(h -> h.getFechaCambio()).reduce((a, b) -> b).orElse(null);
            event = new CambioEstadoDonacionEvent(event.eventId(), registros.findIdByDonacionId(d.getId()).orElseThrow(),
                    d.getId(), d.getEstado(), d.getEntidadAsignada() == null ? null : d.getEntidadAsignada().getId(),
                    fechaEntrega, (long) d.getHistorialEstados().size(), "DONACIONES", d.getFechaUltimaModificacion());
        } else {
            event = new CambioEstadoDonacionEvent(event.eventId(), event.registroDonacionId(), null, event.estadoDonacion(),
                    null, null, null, "DONACIONES", java.time.LocalDateTime.now());
        }
        eventsPublisher.publicar(
                event,
                exchange,
                routingKeyCambioEstadoDonacion,
                event.eventId(),
                TipoEventoPublicado.CAMBIO_ESTADO_DONACION);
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
                bien.getCantidad(),
                bien.getFoto() != null ? bien.getFoto().getLink() : null
        );
    }

    private List<BienDTO> mapearBienes(List<Bien> bienes) {
        return bienes.stream()
                .map(this::mapearBien)
                .toList();
    }

    @Recover
    public void recuperarPublicacion(
            AmqpException ex,
            CambioEstadoDonacionEvent event) {

        log.error(
                "No se pudo publicar el evento RegistroDonacionCreado " +
                        "después de agotar los reintentos. eventId={}, registroDonacionId={}",
                event.eventId(),
                event.registroDonacionId(),
                ex
        );
    }
}
