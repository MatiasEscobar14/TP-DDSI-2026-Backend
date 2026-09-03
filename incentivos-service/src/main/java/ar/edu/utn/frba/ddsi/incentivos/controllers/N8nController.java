package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import ar.edu.utn.frba.ddsi.incentivos.services.n8n.N8nService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class N8nController {

    @Autowired
    private N8nService n8nService;

    @PostMapping("/insignias")
    public ResponseEntity<Void> notificarNuevaInsignia(@RequestBody NotificationInsigniaRequest request) {
        n8nService.notificarNuevaInsignia(request);
        return ResponseEntity.ok().build();
    }
}

