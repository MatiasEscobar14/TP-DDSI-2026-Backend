package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AdaptadaWPP {

    @Value("${twilio.account_sid}")
    private String accountSid;

    @Value("${twilio.auth_token}")
    private String authToken;

    @Value("${twilio.phone_number_wpp}")
    private String fromNumber;

    public Boolean enviarWPP(Destinatario destinatario, String mensaje) {
        try {
            Twilio.init(this.accountSid, this.authToken);
            Message message = Message.creator(
                            new com.twilio.type.PhoneNumber("whatsapp:" + destinatario.contacto()),
                            new com.twilio.type.PhoneNumber("whatsapp:" + this.fromNumber),
                            mensaje)
                    .create();

            return message.getSid() != null;
        } catch (Exception e) {
            return false;
        }

    }
}
