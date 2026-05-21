package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.IEventoService;
import org.springframework.stereotype.Service;

@Service
public class EventoService implements IEventoService {

    private final INotificacionRepository notificacionRepository;

    public EventoService(INotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    public void serNotificadoPorInactividad(DonanteRequest donante) {
        String asunto = "Aviso de inactividad";
        String mensaje = String.format("%s, este es un mensaje para incentivarte a donar, no tuviste interaccion con la página durante 20 días", donante.nombre() );

        Destinatario destinatario = new Destinatario(donante.nombre(), donante.contacto());
        MedioNotificacion medio = mapearMedio(donante.medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        this.notificacionRepository.save(notificacion);
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionEntidadRequest asignacionEntidad) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que te asignaron una nueva donacion: Descripcion: %s, SubCategoria: %s", asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getDonacion().descripcion(), asignacionEntidad.getDonacion().subCategoria() );

        Destinatario destinatario = new Destinatario(asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getEntidad().contacto());
        MedioNotificacion medio = mapearMedio(asignacionEntidad.getEntidad().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        this.notificacionRepository.save(notificacion);

    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionDonanteRequest asignacionDonante) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que una donacion tuya fue asignada: Descripcion: %s, SubCategoria: %s", asignacionDonante.getDonante().nombre(), asignacionDonante.getDonacion().descripcion(), asignacionDonante.getDonacion().subCategoria() );

        Destinatario destinatario = new Destinatario(asignacionDonante.getDonante().nombre(), asignacionDonante.getDonante().contacto());
        MedioNotificacion medio = mapearMedio(asignacionDonante.getDonante().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        this.notificacionRepository.save(notificacion);
    }

    @Override
    public void serNotificadoPorCumplimientoMision(CumplimientoMisionRequest cumplimientoMision) {
        String asunto = "¡Misión Cumplida!";
        String mensaje = String.format("¡Felicitaciones %s! Has cumplido la misión: %s", cumplimientoMision.getDonante().nombre(), cumplimientoMision.getNombreMision());

        Destinatario destinatario = new Destinatario(cumplimientoMision.getDonante().nombre(), cumplimientoMision.getDonante().contacto());
        MedioNotificacion medio = mapearMedio(cumplimientoMision.getDonante().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        this.notificacionRepository.save(notificacion);
    }

    @Override
    public void serNotificadoPorCambioCategoria(CambioCategoriaRequest cambioCategoria) {
        String asunto = "Cambio de Categoría";
        String mensaje = String.format("¡Felicitaciones %s! Has subido de categoría. Tu nueva categoría es: %s", cambioCategoria.getDonante().nombre(), cambioCategoria.getNuevaCategoria());

        Destinatario destinatario = new Destinatario(cambioCategoria.getDonante().nombre(), cambioCategoria.getDonante().contacto());
        MedioNotificacion medio = mapearMedio(cambioCategoria.getDonante().medio());

        Notificacion notificacion = new Notificacion(destinatario, asunto, mensaje, medio);
        this.notificacionRepository.save(notificacion);
    }

    public MedioNotificacion mapearMedio(String medio) {
        return switch (medio.toLowerCase()) {
            case "correo" -> MedioNotificacion.CORREO;
            case "sms" -> MedioNotificacion.SMS;
            default -> MedioNotificacion.WHATSAPP;
        };
    }
}
