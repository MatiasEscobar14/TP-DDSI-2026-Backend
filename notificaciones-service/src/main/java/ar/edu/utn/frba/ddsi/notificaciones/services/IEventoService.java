package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.*;

public interface IEventoService {
    void serNotificadoPorInactividad(DonanteRequest donante);

    void serNotificadoPorAsignacion(AsignacionEntidadRequest asignacionEntidad);

    void serNotificadoPorAsignacion(AsignacionDonanteRequest asignacionDonante);

    void serNotificadoPorCumplimientoMision(CumplimientoMisionRequest cumplimientoMision);

    void serNotificadoPorCambioCategoria(CambioCategoriaRequest cambioCategoria);
    }
