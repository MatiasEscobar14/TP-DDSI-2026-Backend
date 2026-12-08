package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.services.impl.RutaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logistica")
@RequiredArgsConstructor
public class WebhookController {
    private final RutaService rutaService;
    private final ar.edu.utn.frba.ddsi.logistica.services.impl.ExclusionPlanificacion exclusion;

    @PostMapping("/callback")
    public ResponseEntity<String> recibirRutas(
            @RequestBody String rawBody,
            @RequestHeader("X-Signature") String signature) {
        if (!rutaService.esFirmaValida(rawBody, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Firma inválida");
        }
        exclusion.ejecutar("planificacion", () -> { rutaService.procesarEventoAsincrono(rawBody); return null; });
        return ResponseEntity.ok("Evento recibido");
    }
}
