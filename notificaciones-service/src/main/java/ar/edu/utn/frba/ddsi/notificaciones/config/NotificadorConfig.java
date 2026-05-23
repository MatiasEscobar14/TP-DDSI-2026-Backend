package ar.edu.utn.frba.ddsi.notificaciones.config;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdapterCorreo;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdapterSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters.AdapterWPP;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.EstrategiaNotificadorCorreo;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.EstrategiaNotificadorSMS;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.estrategiasNotificacion.EstrategiaNotificadorWPP;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador.Notificador;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificadorConfig {

    @Bean
    public Notificador notificadorCorreo(AdapterCorreo adapterCorreo) {
        return new Notificador(new EstrategiaNotificadorCorreo(adapterCorreo));
    }

    @Bean
    public Notificador notificadorSMS(AdapterSMS adapterSMS) {
        return new Notificador(new EstrategiaNotificadorSMS(adapterSMS));
    }

    @Bean
    public Notificador notificadorWPP(AdapterWPP adapterWPP) {
        return new Notificador(new EstrategiaNotificadorWPP(adapterWPP));
    }
}
