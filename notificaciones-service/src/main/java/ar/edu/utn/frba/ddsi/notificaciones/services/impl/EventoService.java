package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Contacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.TipoEstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.IEventoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EventoService implements IEventoService {

    private final Notificador notificadorCorreo;
    private final Notificador notificadorSMS;
    private final Notificador notificadorWPP;
    private final INotificacionRepository notificacionRepository;
    private final Integer maxRetries;

    public EventoService(Notificador notificadorCorreo, Notificador notificadorSMS, Notificador notificadorWPP, INotificacionRepository notificacionRepository, @Value("${notificaciones.max-retries}") Integer maxRetries) {
        this.notificadorCorreo = notificadorCorreo;
        this.notificadorSMS = notificadorSMS;
        this.notificadorWPP = notificadorWPP;
        this.notificacionRepository = notificacionRepository;
        this.maxRetries = maxRetries;
    }

    @Override
    public void serNotificadoPorInactividad(DonanteRequest donante) {
        String asunto = "Aviso de inactividad";
        String mensaje = String.format("%s, este es un mensaje para incentivarte a donar, no tuviste interaccion con la página durante 20 días", donante.nombre() );

        this.crearYProcesarNotificacion(donante.nombre(), donante.contactos(), asunto, mensaje);
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionEntidadRequest asignacionEntidad) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que te asignaron una nueva donacion: Descripcion: %s, SubCategoria: %s", asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getDonacion().descripcion(), asignacionEntidad.getDonacion().subCategoria() );

        this.crearYProcesarNotificacion(asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getEntidad().contactos(), asunto, mensaje);
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionDonanteRequest asignacionDonante) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que una donacion tuya fue asignada: Descripcion: %s, SubCategoria: %s", asignacionDonante.getDonante().nombre(), asignacionDonante.getDonacion().descripcion(), asignacionDonante.getDonacion().subCategoria() );

        this.crearYProcesarNotificacion(asignacionDonante.getDonante().nombre(), asignacionDonante.getDonante().contactos(), asunto, mensaje);
    }

    @Override
    public void serNotificadoPorCumplimientoMision(CumplimientoMisionRequest cumplimientoMision) {
        String asunto = "¡Misión Cumplida!";
        String mensaje = String.format("¡Felicitaciones %s! Has cumplido la misión: %s", cumplimientoMision.getDonante().nombre(), cumplimientoMision.getNombreMision());

        this.crearYProcesarNotificacion(cumplimientoMision.getDonante().nombre(), cumplimientoMision.getDonante().contactos(), asunto, mensaje);
    }

    @Override
    public void serNotificadoPorCambioCategoria(CambioCategoriaRequest cambioCategoria) {
        String asunto = "Cambio de Categoría";
        String mensaje = String.format("¡Felicitaciones %s! Has subido de categoría. Tu nueva categoría es: %s", cambioCategoria.getDonante().nombre(), cambioCategoria.getNuevaCategoria());

        this.crearYProcesarNotificacion(cambioCategoria.getDonante().nombre(), cambioCategoria.getDonante().contactos(), asunto, mensaje);
    }

    private void crearYProcesarNotificacion(String nombre, List<ContactoRequest> contactosRequest, String asunto, String mensaje) {
        List<Contacto> contactos = contactosRequest.stream()
                .map(c -> new Contacto(c.medio(), c.contacto(), c.predeterminado()))
                .collect(Collectors.toList());

        Contacto contactoPredeterminado = contactos.stream()
                .filter(Contacto::predeterminado)
                .findFirst()
                .orElse(contactos.getFirst());

        Destinatario destinatario = new Destinatario(nombre, contactos);
        MedioNotificacion medio = mapearMedio(contactoPredeterminado.medio());

        Notificacion notificacion = new Notificacion(destinatario, contactoPredeterminado.contacto(), asunto, mensaje, medio);
        notificacion = this.notificacionRepository.save(notificacion);

        this.procesarEnvio(notificacion);
    }

    private MedioNotificacion mapearMedio(String medio) {
        return switch (medio.toLowerCase()) {
            case "correo" -> MedioNotificacion.CORREO;
            case "sms" -> MedioNotificacion.SMS;
            default -> MedioNotificacion.WHATSAPP;
        };
    }

    @Async
    protected void procesarEnvio(Notificacion notificacion) {
        notificacion.cambiarEstado(TipoEstadoNotificacion.EN_PROCESO, "Esta en proceso de envío");
        this.notificacionRepository.save(notificacion);

        MedioNotificacion medio = notificacion.getMedioNotificacion();
        Notificador notificador;

        switch(medio) {
            case CORREO -> notificador = this.notificadorCorreo;
            case SMS -> notificador = this.notificadorSMS;
            default -> notificador = this.notificadorWPP;
        }
        
        notificador.notificarUsuario(notificacion);
        this.notificacionRepository.save(notificacion);
    }

    @Scheduled(fixedDelay = 300000) // Cada 5 minutos
    public void reintentarNotificacionesFallidas() {
        this.notificacionRepository.findAll().stream()
            .filter(n -> n.estadoActual().getTipoEstado() == TipoEstadoNotificacion.FALLIDA)
            .filter(n -> n.cantidadReintentos() < this.maxRetries)
            .forEach(this::procesarEnvio);
    }

    @Scheduled(fixedDelay = 900000) // Cada 15 minutos
    public void reintentarPorOtroMedio() {
        this.notificacionRepository.findAll().stream()
                .filter(n -> n.estadoActual().getTipoEstado() == TipoEstadoNotificacion.FALLIDA)
                .filter(n -> n.cantidadReintentos().equals(this.maxRetries))
                .filter(n -> !Boolean.TRUE.equals(n.getIntentadoAlternativo()))
                .forEach(this::procesarEnvioPorOtroMedio);
    }

    public void procesarEnvioPorOtroMedio(Notificacion notificacion) {
        notificacion.setIntentadoAlternativo(true);
        this.notificacionRepository.save(notificacion);

        Optional<Contacto> contactoAlternativo = notificacion.getDestinatario().contactos().stream()
                .filter(c -> !c.contacto().equals(notificacion.getContactoDestino()))
                .findFirst();

        if (contactoAlternativo.isPresent()) {
            Contacto alt = contactoAlternativo.get();
            Notificacion nuevaNotificacion = new Notificacion(
                    notificacion.getDestinatario(),
                    alt.contacto(),
                    notificacion.getAsunto(),
                    notificacion.getMensaje(),
                    mapearMedio(alt.medio())
            );
            
            notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "Reintento por medio alternativo iniciado: " + alt.medio());
            this.notificacionRepository.save(notificacion);
            
            this.notificacionRepository.save(nuevaNotificacion);
            this.procesarEnvio(nuevaNotificacion);
        } else {
            notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "No se encontró medio alternativo para reintento");
            this.notificacionRepository.save(notificacion);
        }
    }
}
