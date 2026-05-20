package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.IEstrategiaNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class NotificadorTest {

    @Test
    public void notificadorTestCorreo() {
        Notificacion notificacion = new Notificacion(1L, "Notificacion importante", "Hola!", MedioNotificacion.CORREO);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        Destinatario destinatario = new Destinatario("jose", "carmona", "asd@gmail.com");

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(destinatario, notificacion1));
    }

    @Test
    public void notificadorTestSMS() {
        Notificacion notificacion = new Notificacion(1L, "Notificacion importante", "Hola!", MedioNotificacion.SMS);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        Destinatario destinatario = new Destinatario("jose", "carmona", "asd@gmail.com");

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(destinatario, notificacion1));
    }

    @Test
    public void notificadorTestWPP() {
        Notificacion notificacion = new Notificacion(1L,"Notificacion importante", "Hola!", MedioNotificacion.WHATSAPP);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        Destinatario destinatario = new Destinatario("jose", "carmona", "+11111");

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(destinatario, notificacion1));
    }
}