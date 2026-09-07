package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Contacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.IEstrategiaNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

class NotificadorTest {

    @Test
    public void notificadorTestCorreo() {
        Contacto contactoPredeterminado = new Contacto("correo", "asd@gmail.com", true );
        List<Contacto> contactos = new ArrayList<>();
        contactos.add(contactoPredeterminado);

        Destinatario destinatario = new Destinatario("jose", contactos);

        Notificacion notificacion = new Notificacion(destinatario,contactoPredeterminado.getContacto(), "Notificacion importante", "Hola!", MedioNotificacion.CORREO);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        when(estrategiaNotificador.notificarUsuario(contactoPredeterminado.getContacto(), notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        Assertions.assertTrue(notificador.notificarUsuario(notificacion));
    }

    @Test
    public void notificadorTestSMS() {
        Contacto contactoPredeterminado = new Contacto("sms", "+111", true );
        List<Contacto> contactos = new ArrayList<>();
        contactos.add(contactoPredeterminado);

        Destinatario destinatario = new Destinatario("jose", contactos);

        Notificacion notificacion = new Notificacion(destinatario, contactoPredeterminado.getContacto(), "Notificacion importante", "Hola!", MedioNotificacion.SMS);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        when(estrategiaNotificador.notificarUsuario(contactoPredeterminado.getContacto(), notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        Assertions.assertTrue(notificador.notificarUsuario(notificacion));
    }

    @Test
    public void notificadorTestWPP() {
        Contacto contactoPredeterminado = new Contacto("wpp", "+11111", true );
        List<Contacto> contactos = new ArrayList<>();
        contactos.add(contactoPredeterminado);

        Destinatario destinatario = new Destinatario("jose", contactos);

        Notificacion notificacion = new Notificacion(destinatario, contactoPredeterminado.getContacto(), "Notificacion importante", "Hola!", MedioNotificacion.WHATSAPP);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        when(estrategiaNotificador.notificarUsuario(contactoPredeterminado.getContacto(), notificacion.getAsunto(), notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        Assertions.assertTrue(notificador.notificarUsuario(notificacion));
    }
}