package ar.edu.utn.frba.ddsi.notificaciones.models.entities.adapters;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class AdaptadaCorreo {

    @Value("${resend.api_key:}")
    private String claveApi;

    @Value("${resend.from_email:}")
    private String correoRemitente;

    @Value("${resend.allowed_emails:}")
    private String configuracionCorreosPermitidos;

    private volatile Resend clienteResend;
    private Set<String> correosPermitidos = Set.of();

    @PostConstruct
    void inicializar() {
        if (this.claveApi != null && !this.claveApi.isBlank()) {
            this.clienteResend = new Resend(this.claveApi);
        }
        if (this.configuracionCorreosPermitidos != null && !this.configuracionCorreosPermitidos.isBlank()) {
            this.correosPermitidos = Arrays.stream(this.configuracionCorreosPermitidos.split("[,\\s]+"))
                    .map(correo -> correo.trim().toLowerCase(Locale.ROOT))
                    .filter(correo -> !correo.isBlank())
                    .collect(Collectors.toSet());
            log.info("Resend configurado con lista de correos permitidos ({} destinatarios)", this.correosPermitidos.size());
        }
    }

    public Boolean enviarCorreo(String contacto, String asunto, String mensaje) {
        if (contacto == null || contacto.isBlank()) {
            return false;
        }

        if (!this.correosPermitidos.isEmpty() && !this.correosPermitidos.contains(contacto.trim().toLowerCase(Locale.ROOT))) {
            log.debug("Envío externo omitido para {} por filtro de correos permitidos", contacto);
            return true;
        }

        Resend cliente = obtenerClienteResend();
        if (cliente == null || this.correoRemitente == null || this.correoRemitente.isBlank()) {
            log.warn("Resend no configurado, no se pudo enviar correo a {}", contacto);
            return false;
        }

        CreateEmailOptions opcionesCorreo = CreateEmailOptions.builder()
                .from(this.correoRemitente)
                .to(contacto.trim())
                .subject(asunto)
                .text(mensaje)
                .build();

        try {
            CreateEmailResponse respuestaEnvio = cliente.emails().send(opcionesCorreo);
            return respuestaEnvio != null && respuestaEnvio.getId() != null;
        } catch (Exception excepcionEnvio) {
            log.warn("Error enviando correo a {} via Resend: {}", contacto, excepcionEnvio.getMessage());
            return false;
        }
    }

    private Resend obtenerClienteResend() {
        if (this.clienteResend != null) {
            return this.clienteResend;
        }
        if (this.claveApi == null || this.claveApi.isBlank()) {
            return null;
        }
        synchronized (this) {
            if (this.clienteResend == null) {
                this.clienteResend = new Resend(this.claveApi);
            }
            return this.clienteResend;
        }
    }
}
