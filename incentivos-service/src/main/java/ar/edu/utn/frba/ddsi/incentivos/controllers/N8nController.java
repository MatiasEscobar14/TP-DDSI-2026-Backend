package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.NotificationInsigniaRequest;
import ar.edu.utn.frba.ddsi.incentivos.services.N8nService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook-test/api/insignias")
public class N8nController {

    @Autowired
    private N8nService n8nService;

    @PostMapping
    public void notificarNuevaInsignia(@RequestBody NotificationInsigniaRequest request) {
        n8nService.notificarNuevaInsignia(request);
    }}

