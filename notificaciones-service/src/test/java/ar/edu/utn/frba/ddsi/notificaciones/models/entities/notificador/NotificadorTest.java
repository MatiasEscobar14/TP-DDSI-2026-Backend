package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdaptadaWPP;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdapterCorreo;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdapterSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdapterWPP;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.IEstrategiaNotificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.NotificadorCorreo;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.NotificadorSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.NotificadorWPP;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.MedioNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.*;

class NotificadorTest {

    @Test
    public void notificadorTestCorreo() {
        Notificacion notificacion = new Notificacion(1L,"Hola!", MedioNotificacion.CORREO);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        Destinatario destinatario = new Destinatario("jose", "carmona", "asd@gmail.com");

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(destinatario, notificacion1));
    }

    @Test
    public void notificadorTestSMS() {
        Notificacion notificacion = new Notificacion(1L,"Hola!", MedioNotificacion.SMS);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        Destinatario destinatario = new Destinatario("jose", "carmona", "asd@gmail.com");

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(destinatario, notificacion1));
    }

    @Test
    public void notificadorTestWPP() {
        Notificacion notificacion = new Notificacion(1L,"Hola!", MedioNotificacion.WHATSAPP);

        IEstrategiaNotificador estrategiaNotificador = mock(IEstrategiaNotificador.class);

        Destinatario destinatario = new Destinatario("jose", "carmona", "+11111");

        when(estrategiaNotificador.notificarUsuario(destinatario, notificacion.getMensaje())).thenReturn(true);

        Notificador notificador = new Notificador(estrategiaNotificador);

        notificador.agregarNotificacion(notificacion);

        Notificacion notificacion1 = notificador.getNotificacionesPendientes().getFirst();

        Assertions.assertTrue(notificador.notificarUsuario(destinatario, notificacion1));
    }
}