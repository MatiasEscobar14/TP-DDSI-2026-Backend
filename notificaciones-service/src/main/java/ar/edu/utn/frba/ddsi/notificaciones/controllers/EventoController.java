package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.services.IEventoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notificaciones-service/eventos")
public class EventoController {

    private final IEventoService eventoService;

    public EventoController(IEventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping("/inactividadDonante")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void serNotificadoPorInactividad(@RequestBody DonanteRequest donante) {
        this.eventoService.serNotificadoPorInactividad(donante);
    }

    @PostMapping("/asignacionEntidad")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void serNotificadoPorAsignacionEntidad(@RequestBody AsignacionEntidadRequest asignacionEntidad) {
        this.eventoService.serNotificadoPorAsignacion(asignacionEntidad);
    }

    @PostMapping("/asignacionDonante")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void serNotificadoPorAsignacionDonante(@RequestBody AsignacionDonanteRequest asignacionDonante) {
        this.eventoService.serNotificadoPorAsignacion(asignacionDonante);
    }

    @PostMapping("/cumplimientoMision")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void serNotificadoPorCumplimientoMision(@RequestBody CumplimientoMisionRequest cumplimientoMision) {
        this.eventoService.serNotificadoPorCumplimientoMision(cumplimientoMision);
    }

    @PostMapping("/cambioCategoria")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void serNotificadoPorCambioCategoria(@RequestBody CambioCategoriaRequest cambioCategoria) {
        this.eventoService.serNotificadoPorCambioCategoria(cambioCategoria);
    }
}
