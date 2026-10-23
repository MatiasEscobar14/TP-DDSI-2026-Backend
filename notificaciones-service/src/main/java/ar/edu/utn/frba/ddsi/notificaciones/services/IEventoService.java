package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.*;

public interface IEventoService {
    void serNotificadoPorInactividad(DonanteEvent donante);
    void serNotificadoPorAsignacion(AsignacionEntidadEvent asignacionEntidad);
    void serNotificadoPorAsignacion(AsignacionDonanteEvent asignacionDonante);
    void serNotificadoPorCumplimientoMision(CumplimientoMisionEvent cumplimientoMision);
    void serNotificadoPorCambioCategoria(CambioCategoriaEvent cambioCategoria);
    void serNotificadoPorInicioRuta(InicioRutaEvent inicioRuta);
    void serNotificadoPorEntregaExitosa(EntregaExitosaEvent entregaExitosa);
    void serNotificadoPorEntregaFallida(EntregaFallidaEvent entregaFallida);
    void serNotificadoPorBienvenidaDonante(BienvenidaDonanteEvent bienvenidaDonante);
}
