package ar.edu.utn.frba.ddsi.incentivos.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook")
public class MetaWebhookController {

    @Value("${meta.verify.token}")
    private String metaVerifyToken;

    @GetMapping
    public ResponseEntity<String> verificarWebhook(
            @RequestParam("hub.mode") String hubMode,
            @RequestParam("hub.verify_token") String hubVerifyToken,
            @RequestParam("hub.challenge") String hubChallenge) {

        if ("subscribe".equals(hubMode) && metaVerifyToken.equals(hubVerifyToken)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(hubChallenge);
        }

        return ResponseEntity.status(403).build();
    }
}
