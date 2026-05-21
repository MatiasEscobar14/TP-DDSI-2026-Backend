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
        Destinatario destinatario = new Destinatario("jose", "asd@gmail.com");

        Notificacion notificacion = new Notificacion(destinatario, "Notificacion importante", "Hola!", MedioNotificacion.CORREO);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(notificacion1));
    }

    @Test
    public void notificadorTestSMS() {
        Destinatario destinatario = new Destinatario("jose", "+111");

        Notificacion notificacion = new Notificacion(destinatario, "Notificacion importante", "Hola!", MedioNotificacion.SMS);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(notificacion1));
    }

    @Test
    public void notificadorTestWPP() {
        Destinatario destinatario = new Destinatario("jose", "+11111");

        Notificacion notificacion = new Notificacion(destinatario,"Notificacion importante", "Hola!", MedioNotificacion.WHATSAPP);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(notificacion1));
    }
}