package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Contacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.TipoEstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.IEventoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EventoService implements IEventoService {

    private static final int LIMITE_REINTENTOS_POR_CICLO = 50;

    private final Notificador notificadorCorreo;
    private final Notificador notificadorSMS;
    private final Notificador notificadorWPP;
    private final INotificacionRepository notificacionRepository;
    private final Integer maxRetries;
    private final String adminCorreos;
    private final String adminSms;
    private final String adminWhatsapp;

    public EventoService(
            Notificador notificadorCorreo,
            Notificador notificadorSMS,
            Notificador notificadorWPP,
            INotificacionRepository notificacionRepository,
            @Value("${notificaciones.max-retries}") Integer maxRetries,
            @Value("${notificaciones.administradores.correos}") String adminCorreos,
            @Value("${notificaciones.administradores.sms}") String adminSms,
            @Value("${notificaciones.administradores.whatsapp}") String adminWhatsapp
    ) {
        this.notificadorCorreo = notificadorCorreo;
        this.notificadorSMS = notificadorSMS;
        this.notificadorWPP = notificadorWPP;
        this.notificacionRepository = notificacionRepository;
        this.maxRetries = maxRetries;
        this.adminCorreos = adminCorreos;
        this.adminSms = adminSms;
        this.adminWhatsapp = adminWhatsapp;
    }

    @Override
    public void serNotificadoPorInactividad(DonanteEvent donante) {
        String asunto = "Aviso de inactividad";
        String mensaje = String.format("%s, este es un mensaje para incentivarte a donar, no tuviste interaccion con la página durante 20 días", donante.nombre() );

        this.crearYProcesarNotificacion(donante.nombre(), donante.contactos(), asunto, mensaje, donante.usuarioId());
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionEntidadEvent asignacionEntidad) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que te asignaron una nueva donacion: Descripcion: %s, SubCategoria: %s", asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getDonacion().descripcion(), asignacionEntidad.getDonacion().subCategoria() );

        this.crearYProcesarNotificacion(asignacionEntidad.getEntidad().razonSocial(), asignacionEntidad.getEntidad().contactos(), asunto, mensaje, asignacionEntidad.getEntidad().usuarioId());
    }

    @Override
    public void serNotificadoPorAsignacion(AsignacionDonanteEvent asignacionDonante) {
        String asunto = "Aviso de asignacion de donacion";
        String mensaje = String.format("%s, este es un mensaje para avisarte que una donacion tuya fue asignada: Descripcion: %s, SubCategoria: %s", asignacionDonante.getDonante().nombre(), asignacionDonante.getDonacion().descripcion(), asignacionDonante.getDonacion().subCategoria() );

        this.crearYProcesarNotificacion(asignacionDonante.getDonante().nombre(), asignacionDonante.getDonante().contactos(), asunto, mensaje, asignacionDonante.getDonante().usuarioId());
    }

    @Override
    public void serNotificadoPorCumplimientoMision(CumplimientoMisionEvent cumplimientoMision) {
        String asunto = "¡Misión Cumplida!";
        String mensaje = String.format("¡Felicitaciones %s! Has cumplido la misión: %s", cumplimientoMision.getDonante().nombre(), cumplimientoMision.getNombreMision());

        this.crearYProcesarNotificacion(cumplimientoMision.getDonante().nombre(), cumplimientoMision.getDonante().contactos(), asunto, mensaje, cumplimientoMision.getDonante().usuarioId());
    }

    @Override
    public void serNotificadoPorCambioCategoria(CambioCategoriaEvent cambioCategoria) {
        String asunto = "Cambio de Categoría";
        String mensaje = String.format("¡Felicitaciones %s! Has subido de categoría. Tu nueva categoría es: %s", cambioCategoria.getDonante().nombre(), cambioCategoria.getNuevaCategoria());

        this.crearYProcesarNotificacion(cambioCategoria.getDonante().nombre(), cambioCategoria.getDonante().contactos(), asunto, mensaje, cambioCategoria.getDonante().usuarioId());
    }

    @Override
    public void serNotificadoPorInicioRuta(InicioRutaEvent inicioRuta) {
        String asunto = "Seguimiento en tiempo real: ¡Ruta de entrega iniciada!";
        
        inicioRuta.getDonantes().forEach(d -> {
            String mensaje = String.format(
                "Hola %s,\n\nTe informamos que el chofer ha iniciado la ruta de distribución en la cual participa tu donación.\n" +
                "Podés realizar el seguimiento de la entrega en tiempo real ingresando al siguiente enlace al mapa interactivo:\n%s\n\n" +
                "¡Muchas gracias!",
                d.nombre(), inicioRuta.getLinkMapa()
            );
            this.crearYProcesarNotificacion(d.nombre(), d.contactos(), asunto, mensaje, d.usuarioId(), inicioRuta.getEventId());
        });

        inicioRuta.getEntidades().forEach(e -> {
            String mensaje = String.format(
                "Hola %s,\n\nTe informamos que el chofer ha iniciado la ruta de entrega hacia tu entidad.\n" +
                "Podés realizar el seguimiento de la entrega y ver su ubicación en tiempo real ingresando al siguiente enlace al mapa interactivo:\n%s\n\n" +
                "¡Que tengas un excelente día!",
                e.razonSocial(), inicioRuta.getLinkMapa()
            );
            this.crearYProcesarNotificacion(e.razonSocial(), e.contactos(), asunto, mensaje, e.usuarioId(), inicioRuta.getEventId());
        });
    }

    @Override
    public void serNotificadoPorEntregaExitosa(EntregaExitosaEvent entregaExitosa) {
        String asunto = "Confirmación de Entrega Exitosa - Comprobante de Recepción";
        
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String fechaHoraStr = entregaExitosa.getComprobante().getFechaHora().format(formatter);
        String patenteCamion = entregaExitosa.getComprobante().getCamionResponsable().patente();

        String mensajeDonante = String.format(
            "Hola %s,\n\n¡Excelentes noticias! La entidad beneficiaria %s ha confirmado la recepción satisfactoria de tu donación.\n\n" +
            "Detalles del Comprobante de Entrega:\n" +
            "- Fecha y Hora: %s\n" +
            "- Camión responsable: %s\n\n" +
            "Queremos agradecerte enormemente por tu valiosa colaboración y compromiso constante.",
            entregaExitosa.getDonante().nombre(),
            entregaExitosa.getEntidad().razonSocial(),
            fechaHoraStr,
            patenteCamion
        );

        String mensajeEntidad = String.format(
            "Hola %s,\n\nConfirmamos que has registrado con éxito la recepción satisfactoria de la donación provista por %s.\n\n" +
            "Detalles del Comprobante de Entrega:\n" +
            "- Fecha y Hora: %s\n" +
            "- Camión responsable: %s\n\n" +
            "¡Muchas gracias por tu trabajo diario y colaboración en nuestra red!",
            entregaExitosa.getEntidad().razonSocial(),
            entregaExitosa.getDonante().nombre(),
            fechaHoraStr,
            patenteCamion
        );

        this.crearYProcesarNotificacion(entregaExitosa.getDonante().nombre(), entregaExitosa.getDonante().contactos(), asunto, mensajeDonante, entregaExitosa.getDonante().usuarioId());
        this.crearYProcesarNotificacion(entregaExitosa.getEntidad().razonSocial(), entregaExitosa.getEntidad().contactos(), asunto, mensajeEntidad, entregaExitosa.getEntidad().usuarioId());
    }

    @Override
    public void serNotificadoPorEntregaFallida(EntregaFallidaEvent entregaFallida) {
        String asunto = "Novedad sobre entrega de donación - No satisfactoria";
        String motivo = entregaFallida.getMotivo();
        boolean sePuedeReplanificar = !motivo.toLowerCase().contains("vencimiento") 
                && !motivo.toLowerCase().contains("vencido") 
                && !motivo.toLowerCase().contains("expirado");

        String replanificacionMsg;
        if (sePuedeReplanificar) {
            replanificacionMsg = "La entrega se encuentra sujeta a replanificación. Se ha dejado constancia en el sistema y se generará una nueva asignación de ruta para la donación a la brevedad.";
        } else {
            replanificacionMsg = "Debido al motivo indicado (vencimiento de los bienes), la donación ha quedado registrada como fallida definitiva y no podrá ser replanificada.";
        }

        String mensajeDonante = String.format(
            "Hola %s,\n\nTe informamos que la entrega de tu donación a la entidad %s no pudo concretarse por el siguiente motivo: %s.\n\n" +
            "%s\n\n" +
            "Agradecemos enormemente tu compromiso y te mantendremos al tanto de cualquier novedad.",
            entregaFallida.getDonante().nombre(),
            entregaFallida.getEntidad().razonSocial(),
            motivo,
            replanificacionMsg
        );

        String mensajeEntidad = String.format(
            "Hola %s,\n\nLamentamos informarte que la entrega de la donación provista por %s no pudo concretarse por el siguiente motivo: %s.\n\n" +
            "%s\n\n" +
            "Quedamos a tu disposición por cualquier consulta.",
            entregaFallida.getEntidad().razonSocial(),
            entregaFallida.getDonante().nombre(),
            motivo,
            replanificacionMsg
        );

        String mensajeAdmin = String.format(
            "Estimado Administrador,\n\nTe informamos que la entrega de la donación provista por %s para la entidad %s no pudo concretarse.\n\n" +
            "Detalles del incidente:\n" +
            "- Motivo: %s\n" +
            "- Estado de replanificación: %s\n\n" +
            "Por favor, revisa el estado correspondiente en el sistema.",
            entregaFallida.getDonante().nombre(),
            entregaFallida.getEntidad().razonSocial(),
            motivo,
            sePuedeReplanificar ? "Replanificable (se generará una nueva asignación de ruta)" : "No replanificable (fallida definitiva)"
        );

        this.crearYProcesarNotificacion(entregaFallida.getDonante().nombre(), entregaFallida.getDonante().contactos(), asunto, mensajeDonante, entregaFallida.getDonante().usuarioId());
        this.crearYProcesarNotificacion(entregaFallida.getEntidad().razonSocial(), entregaFallida.getEntidad().contactos(), asunto, mensajeEntidad, entregaFallida.getEntidad().usuarioId());

        if (this.adminCorreos != null && !this.adminCorreos.trim().isEmpty()) {
            for (String email : this.adminCorreos.trim().split("\\s+")) {
                this.crearYProcesarNotificacion(
                        "Administrador",
                        List.of(new ContactoDTO("correo", email, true)),
                        asunto,
                        mensajeAdmin,
                        null
                );
            }
        }

        if (this.adminSms != null && !this.adminSms.trim().isEmpty()) {
            for (String sms : this.adminSms.trim().split("\\s+")) {
                this.crearYProcesarNotificacion(
                        "Administrador",
                        List.of(new ContactoDTO("sms", sms, true)),
                        asunto,
                        mensajeAdmin,
                        null
                );
            }
        }

        if (this.adminWhatsapp != null && !this.adminWhatsapp.trim().isEmpty()) {
            for (String wpp : this.adminWhatsapp.trim().split("\\s+")) {
                this.crearYProcesarNotificacion(
                        "Administrador",
                        List.of(new ContactoDTO("whatsapp", wpp, true)),
                        asunto,
                        mensajeAdmin,
                        null
                );
            }
        }
    }

    @Override
    public void serNotificadoPorBienvenidaDonante(BienvenidaDonanteEvent bienvenidaDonante) {
        String asunto = "Bienvenido a DonaTrack - Credenciales de acceso";
        String mensaje = String.format(
            "Hola %s,\n\n" +
            "Te damos la bienvenida a DonaTrack. Se ha creado tu cuenta en la plataforma.\n\n" +
            "Tus credenciales de acceso son:\n" +
            "- Usuario: %s\n" +
            "- Contraseña: %s\n\n" +
            "Ya podés iniciar sesión para acceder a tu panel principal.",
            bienvenidaDonante.getDonante().nombre(),
            bienvenidaDonante.getNombreDeUsuario(),
            bienvenidaDonante.getContraseniaPorDefecto()
        );

        this.crearYProcesarNotificacion(
            bienvenidaDonante.getDonante().nombre(),
            bienvenidaDonante.getDonante().contactos(),
            asunto,
            mensaje,
            bienvenidaDonante.getDonante().usuarioId()
        );
    }

    private void crearYProcesarNotificacion(String nombre, List<ContactoDTO> contactosRequest, String asunto, String mensaje, Long usuarioId) {
        crearYProcesarNotificacion(nombre, contactosRequest, asunto, mensaje, usuarioId, null);
    }

    private void crearYProcesarNotificacion(String nombre, List<ContactoDTO> contactosRequest, String asunto, String mensaje, Long usuarioId, String eventoId) {
        if (contactosRequest == null || contactosRequest.isEmpty()) {
            log.warn("No se puede notificar a {} (usuarioId={}): sin contactos disponibles", nombre, usuarioId);
            return;
        }

        List<Contacto> contactos = contactosRequest.stream()
                .map(c -> new Contacto(c.medio(), c.contacto(), c.predeterminado()))
                .collect(Collectors.toList());

        Contacto contactoPredeterminado = contactos.stream()
                .filter(c -> Boolean.TRUE.equals(c.getPredeterminado()))
                .findFirst()
                .orElse(contactos.getFirst());

        Destinatario destinatario = new Destinatario(nombre, contactos, usuarioId);
        MedioNotificacion medio = mapearMedio(contactoPredeterminado.getMedio());

        Notificacion notificacion = new Notificacion(destinatario, contactoPredeterminado.getContacto(), asunto, mensaje, medio);
        if (eventoId != null) {
            String clave = java.util.UUID.nameUUIDFromBytes((eventoId + ":" + contactoPredeterminado.getMedio() + ":" + contactoPredeterminado.getContacto())
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
            if (notificacionRepository.existsByClaveEventoDestinatario(clave)) return;
            notificacion.setClaveEventoDestinatario(clave);
            try { notificacion = notificacionRepository.saveAndFlush(notificacion); }
            catch (org.springframework.dao.DataIntegrityViolationException ex) {
                if (notificacionRepository.existsByClaveEventoDestinatario(clave)) return;
                throw ex;
            }
        } else { notificacion = this.notificacionRepository.save(notificacion); }
        this.procesarEnvio(notificacion);
    }

    private MedioNotificacion mapearMedio(String medio) {
        return switch (medio.toLowerCase()) {
            case "correo" -> MedioNotificacion.CORREO;
            case "sms" -> MedioNotificacion.SMS;
            default -> MedioNotificacion.WHATSAPP;
        };
    }

    private void procesarEnvio(Notificacion notificacion) {
        try {
            notificacion.cambiarEstado(TipoEstadoNotificacion.EN_PROCESO, "Esta en proceso de envío");

            MedioNotificacion medio = notificacion.getMedioNotificacion();
            Notificador notificador = switch (medio) {
                case CORREO -> this.notificadorCorreo;
                case SMS -> this.notificadorSMS;
                default -> this.notificadorWPP;
            };

            notificador.notificarUsuario(notificacion);
            this.notificacionRepository.save(notificacion);
        } catch (Exception excepcionEnvio) {
            if (notificacion.getClaveEventoDestinatario() != null && notificacion.getEstadoActual() != TipoEstadoNotificacion.ENVIADA) {
                notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "Error transitorio durante el envío de inicio de ruta");
                this.notificacionRepository.save(notificacion);
            }
            log.error("Error inesperado enviando notificación id={}: {}", notificacion.getId(), excepcionEnvio.getMessage(), excepcionEnvio);
        }
    }

    @Scheduled(fixedDelay = 300000)
    public void reintentarNotificacionesFallidas() {
        this.notificacionRepository.findInicioPendiente(TipoEstadoNotificacion.PENDIENTE, PageRequest.of(0, LIMITE_REINTENTOS_POR_CICLO)).forEach(this::procesarEnvio);
        this.notificacionRepository
                .findPendientesDeReintento(
                        TipoEstadoNotificacion.FALLIDA,
                        this.maxRetries + 1,
                        PageRequest.of(0, LIMITE_REINTENTOS_POR_CICLO)
                )
                .forEach(this::procesarEnvio);
    }

    @Scheduled(fixedDelay = 900000)
    public void reintentarPorOtroMedio() {
        this.notificacionRepository
                .findPendientesDeMedioAlternativo(
                        TipoEstadoNotificacion.FALLIDA,
                        this.maxRetries + 1,
                        PageRequest.of(0, LIMITE_REINTENTOS_POR_CICLO)
                )
                .forEach(this::procesarEnvioPorOtroMedio);
    }

    public void procesarEnvioPorOtroMedio(Notificacion notificacion) {
        notificacion.setIntentadoAlternativo(true);
        this.notificacionRepository.save(notificacion);

        Optional<Contacto> contactoAlternativo = notificacion.getDestinatario().getContactos().stream()
                .filter(contacto -> !contacto.getContacto().equals(notificacion.getContactoDestino()))
                .findFirst();

        if (contactoAlternativo.isPresent()) {
            Contacto alternativo = contactoAlternativo.get();
            Notificacion nuevaNotificacion = new Notificacion(
                    notificacion.getDestinatario(),
                    alternativo.getContacto(),
                    notificacion.getAsunto(),
                    notificacion.getMensaje(),
                    mapearMedio(alternativo.getMedio())
            );

            notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "Reintento por medio alternativo iniciado: " + alternativo.getMedio());
            this.notificacionRepository.save(notificacion);

            nuevaNotificacion = this.notificacionRepository.save(nuevaNotificacion);
            this.procesarEnvio(nuevaNotificacion);
        } else {
            notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "No se encontró medio alternativo para reintento");
            this.notificacionRepository.save(notificacion);
        }
    }
}
