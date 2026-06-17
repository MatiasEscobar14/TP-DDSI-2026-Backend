package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.exception.ApiException;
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

    public Boolean enviarWPP(String contacto, String mensaje) {
        try {
            Twilio.init(this.accountSid, this.authToken);
            Message message = Message.creator(
                            new com.twilio.type.PhoneNumber("whatsapp:" + contacto),
                            new com.twilio.type.PhoneNumber("whatsapp:" + this.fromNumber),
                            mensaje)
                    .create();

            String sid = message.getSid();

            Thread.sleep(2000);

            Message fetchedMessage = Message.fetcher(sid).fetch();

            if (fetchedMessage.getStatus() == Message.Status.FAILED || 
                fetchedMessage.getStatus() == Message.Status.UNDELIVERED) {
                return false;
            }

            return true;
        } catch (ApiException e) {
            return false;
        } catch (Exception e) {
            return false;
        }

    }
}
