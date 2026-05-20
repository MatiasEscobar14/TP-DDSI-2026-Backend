package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.destinatario.Destinatario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.resend.*;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;

@Component
public class AdaptadaCorreo {

    @Value("${resend.api_key}")
    private String apiKey;

    @Value("${resend.from_email}")
    private String fromEmail;

    public Boolean enviarCorreo(Destinatario destinatario, String asunto, String mensaje) {

        Resend resend = new Resend(this.apiKey);

        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(this.fromEmail)
                .to(destinatario.contacto())
                .subject(asunto)
                .text(mensaje)
                .build();

        try {
            CreateEmailResponse data = resend.emails().send(params);
            return data.getId() != null;
        } catch (Exception e) {
            System.err.println("Error al enviar correo" + e.getMessage());
            return false;
        }
    }
}
