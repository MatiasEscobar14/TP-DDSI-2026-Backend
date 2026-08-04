package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.services.impl.RutaService;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/logistica")
public class WebhookController {

    private final RutaService rutaService;

    public WebhookController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    @PostMapping("/callback")
    public ResponseEntity<String> recibirRutas(
            @RequestBody String rawBody,
            @RequestHeader(value = "X-Signature") String signature) {

        // 1. Validar firma (Rápido)
        if (!rutaService.esFirmaValida(rawBody, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Firma inválida");
        }

        // 2. Delegar procesamiento al servicio (Asíncrono)
        rutaService.procesarEventoAsincrono(rawBody);

        // 3. Responder en milisegundos para cumplir los <5s
        return ResponseEntity.ok("Evento recibido");
    }
}
