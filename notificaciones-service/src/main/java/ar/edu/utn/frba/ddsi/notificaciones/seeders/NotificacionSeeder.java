package ar.edu.utn.frba.ddsi.notificaciones.seeders;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Contacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.TipoEstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Notificaciones de prueba para los usuarios de UsuarioSeeder (autenticacion-service).
 * Los usuarioId y contactos coinciden con los seeders de autenticacion-service y donaciones-service.
 * Se crean solo sobre una tabla vacía y no se envían: quedan con su historial de estados ya armado.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionSeeder implements CommandLineRunner {

    private static final Long ADMIN = 1L;
    private static final Long JUAN = 2L;
    private static final Long CARLOS = 3L;
    private static final Long MERCADO_LIBRE = 4L;
    private static final Long FUNDACION_SOLIDARIA = 5L;
    private static final Long COMEDOR_LOS_PIBES = 6L;
    private static final Long ESCUELA_RURAL_12 = 7L;
    private static final Long CENTRO_COMUNITARIO_GUEMES = 8L;

    private final INotificacionRepository notificacionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (notificacionRepository.count() > 0) {
            return;
        }

        List<Notificacion> notificaciones = new ArrayList<>();

        // Donantes humanos
        notificaciones.add(enviada(juan(), "juan@gmail.com", MedioNotificacion.CORREO,
                "Aviso de asignacion de donacion",
                "Juan, este es un mensaje para avisarte que una donacion tuya fue asignada: Descripcion: Camisas talle M, SubCategoria: Camisa"));
        notificaciones.add(enviada(juan(), "juan@gmail.com", MedioNotificacion.CORREO,
                "¡Misión Cumplida!",
                "¡Felicitaciones Juan! Has cumplido la misión: Primera donación"));
        notificaciones.add(conReintento(juan(), "juan@gmail.com", MedioNotificacion.CORREO, "WHATSAPP",
                "Cambio de Categoría",
                "¡Felicitaciones Juan! Has subido de categoría. Tu nueva categoría es: Colaborador"));
        notificaciones.add(enviada(carlos(), "carlos@gmail.com", MedioNotificacion.CORREO,
                "Aviso de inactividad",
                "Carlos, este es un mensaje para incentivarte a donar, no tuviste interaccion con la página durante 20 días"));
        notificaciones.add(pendiente(carlos(), "carlos@gmail.com", MedioNotificacion.CORREO,
                "Seguimiento en tiempo real: ¡Ruta de entrega iniciada!",
                "Hola Carlos,\n\nTe informamos que el chofer ha iniciado la ruta de distribución en la cual participa tu donación."));

        // Donantes jurídicos
        notificaciones.add(enviada(soloCorreo("Mercado Libre SRL", "contacto@mercadolibre.com", MERCADO_LIBRE),
                "contacto@mercadolibre.com", MedioNotificacion.CORREO,
                "Confirmación de Entrega Exitosa - Comprobante de Recepción",
                "Hola Mercado Libre SRL,\n\n¡Excelentes noticias! La entidad beneficiaria Comedor Los Pibes ha confirmado la recepción satisfactoria de tu donación."));
        notificaciones.add(fallida(soloCorreo("Fundacion Solidaria Argentina", "info@fundacionsolidaria.org", FUNDACION_SOLIDARIA),
                "info@fundacionsolidaria.org", MedioNotificacion.CORREO,
                "Novedad sobre entrega de donación - No satisfactoria",
                "Hola Fundacion Solidaria Argentina,\n\nTe informamos que la entrega de tu donación a la entidad Escuela Rural N° 12 no pudo concretarse por el siguiente motivo: Destinatario ausente."));

        // Entidades beneficiarias
        notificaciones.add(enviada(soloCorreo("Comedor Los Pibes", "comedorlospibes@gmail.com", COMEDOR_LOS_PIBES),
                "comedorlospibes@gmail.com", MedioNotificacion.CORREO,
                "Aviso de asignacion de donacion",
                "Comedor Los Pibes, este es un mensaje para avisarte que te asignaron una nueva donacion: Descripcion: Paquetes de arroz, SubCategoria: Arroz"));
        notificaciones.add(enviada(soloCorreo("Escuela Rural N° 12", "escuelarural12@abc.gob.ar", ESCUELA_RURAL_12),
                "escuelarural12@abc.gob.ar", MedioNotificacion.CORREO,
                "Novedad sobre entrega de donación - No satisfactoria",
                "Hola Escuela Rural N° 12,\n\nLamentamos informarte que la entrega de la donación provista por Fundacion Solidaria Argentina no pudo concretarse por el siguiente motivo: Destinatario ausente."));
        notificaciones.add(pendiente(soloCorreo("Centro Comunitario Barrio Güemes", "ccguemes@gmail.com", CENTRO_COMUNITARIO_GUEMES),
                "ccguemes@gmail.com", MedioNotificacion.CORREO,
                "Seguimiento en tiempo real: ¡Ruta de entrega iniciada!",
                "Hola Centro Comunitario Barrio Güemes,\n\nTe informamos que el chofer ha iniciado la ruta de entrega hacia tu entidad."));

        // Administrador
        notificaciones.add(enviada(soloCorreo("Administrador", "admin@donatrack.test", ADMIN),
                "admin@donatrack.test", MedioNotificacion.CORREO,
                "Novedad sobre entrega de donación - No satisfactoria",
                "Estimado Administrador,\n\nTe informamos que la entrega de la donación provista por Fundacion Solidaria Argentina para la entidad Escuela Rural N° 12 no pudo concretarse."));

        notificacionRepository.saveAll(notificaciones);
        log.info("Notificaciones de prueba creadas: {}", notificaciones.size());
    }

    private Notificacion pendiente(Destinatario destinatario, String contactoDestino, MedioNotificacion medio, String asunto, String mensaje) {
        return new Notificacion(destinatario, contactoDestino, asunto, mensaje, medio);
    }

    private Notificacion enviada(Destinatario destinatario, String contactoDestino, MedioNotificacion medio, String asunto, String mensaje) {
        Notificacion notificacion = pendiente(destinatario, contactoDestino, medio, asunto, mensaje);
        notificacion.cambiarEstado(TipoEstadoNotificacion.EN_PROCESO, "Esta en proceso de envío");
        notificacion.cambiarEstado(TipoEstadoNotificacion.ENVIADA, "Enviada correctamente");
        return notificacion;
    }

    private Notificacion fallida(Destinatario destinatario, String contactoDestino, MedioNotificacion medio, String asunto, String mensaje) {
        Notificacion notificacion = pendiente(destinatario, contactoDestino, medio, asunto, mensaje);
        notificacion.cambiarEstado(TipoEstadoNotificacion.EN_PROCESO, "Esta en proceso de envío");
        notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "Error al enviar la notificación");
        notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "No se encontró medio alternativo para reintento");
        notificacion.setIntentadoAlternativo(true);
        return notificacion;
    }

    private Notificacion conReintento(Destinatario destinatario, String contactoDestino, MedioNotificacion medio, String medioAlternativo,
                                      String asunto, String mensaje) {
        Notificacion notificacion = pendiente(destinatario, contactoDestino, medio, asunto, mensaje);
        notificacion.cambiarEstado(TipoEstadoNotificacion.EN_PROCESO, "Esta en proceso de envío");
        notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "Error al enviar la notificación");
        notificacion.cambiarEstado(TipoEstadoNotificacion.FALLIDA, "Reintento por medio alternativo iniciado: " + medioAlternativo);
        notificacion.setIntentadoAlternativo(true);
        return notificacion;
    }

    private Destinatario juan() {
        return new Destinatario("Juan", new ArrayList<>(List.of(
                new Contacto("CORREO", "juan@gmail.com", true),
                new Contacto("WHATSAPP", "+5491122334455", false))), JUAN);
    }

    private Destinatario carlos() {
        return new Destinatario("Carlos", new ArrayList<>(List.of(
                new Contacto("CORREO", "carlos@gmail.com", true),
                new Contacto("WHATSAPP", "+5491177788899", false))), CARLOS);
    }

    private Destinatario soloCorreo(String nombre, String correo, Long usuarioId) {
        return new Destinatario(nombre, new ArrayList<>(List.of(new Contacto("CORREO", correo, true))), usuarioId);
    }
}