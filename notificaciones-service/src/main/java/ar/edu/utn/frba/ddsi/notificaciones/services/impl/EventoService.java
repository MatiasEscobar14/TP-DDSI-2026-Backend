package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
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

        Destinatario destinatario = new Destinatario(donante.nombre(), donante.contacto());
        MedioNotificacion medio = mapearMedio(donante.medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        notificacion = this.notificacionRepository.save(notificacion);

        this.procesarEnvio(notificacion);
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionEntidadRequest asignacionEntidad) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que te asignaron una nueva donacion: Descripcion: %s, SubCategoria: %s", asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getDonacion().descripcion(), asignacionEntidad.getDonacion().subCategoria() );

        Destinatario destinatario = new Destinatario(asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getEntidad().contacto());
        MedioNotificacion medio = mapearMedio(asignacionEntidad.getEntidad().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        notificacion = this.notificacionRepository.save(notificacion);

        this.procesarEnvio(notificacion);
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionDonanteRequest asignacionDonante) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que una donacion tuya fue asignada: Descripcion: %s, SubCategoria: %s", asignacionDonante.getDonante().nombre(), asignacionDonante.getDonacion().descripcion(), asignacionDonante.getDonacion().subCategoria() );

        Destinatario destinatario = new Destinatario(asignacionDonante.getDonante().nombre(), asignacionDonante.getDonante().contacto());
        MedioNotificacion medio = mapearMedio(asignacionDonante.getDonante().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        notificacion = this.notificacionRepository.save(notificacion);

        this.procesarEnvio(notificacion);
    }

    @Override
    public void serNotificadoPorCumplimientoMision(CumplimientoMisionRequest cumplimientoMision) {
        String asunto = "¡Misión Cumplida!";
        String mensaje = String.format("¡Felicitaciones %s! Has cumplido la misión: %s", cumplimientoMision.getDonante().nombre(), cumplimientoMision.getNombreMision());

        Destinatario destinatario = new Destinatario(cumplimientoMision.getDonante().nombre(), cumplimientoMision.getDonante().contacto());
        MedioNotificacion medio = mapearMedio(cumplimientoMision.getDonante().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        notificacion = this.notificacionRepository.save(notificacion);

        this.procesarEnvio(notificacion);
    }

    @Override
    public void serNotificadoPorCambioCategoria(CambioCategoriaRequest cambioCategoria) {
        String asunto = "Cambio de Categoría";
        String mensaje = String.format("¡Felicitaciones %s! Has subido de categoría. Tu nueva categoría es: %s", cambioCategoria.getDonante().nombre(), cambioCategoria.getNuevaCategoria());

        Destinatario destinatario = new Destinatario(cambioCategoria.getDonante().nombre(), cambioCategoria.getDonante().contacto());
        MedioNotificacion medio = mapearMedio(cambioCategoria.getDonante().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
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
}