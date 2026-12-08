package ar.edu.utn.frba.ddsi.logistica.events;
import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.ExclusionPlanificacion;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PublicacionesRutaPendientesTest {
    @Test void fallaRabbitConservaPendienteYReintentaConMismoEventId() {
        var publisher = mock(LogisticaEventPublisher.class);
        var mongo = mock(MongoTemplate.class);
        var entregas = mock(IEntregaRepository.class);
        var worker = new PublicacionesEstadoEntrega(entregas, publisher, mongo);
        Donacion d = new Donacion(); d.setIdDonacion(5L); d.setRegistroDonacionId(2L);
        Entrega e = new Entrega(); e.setId("e"); e.setDonacion(d);
        var historial = new HistorialEstadoEntrega();
        historial.setEstadoNuevo(ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega.ASIGNADA);
        historial.setFechaCambio(java.time.LocalDateTime.now());
        e.getHistorialEstados().add(historial);
        when(entregas.findAll()).thenReturn(List.of(e));
        doThrow(new IllegalStateException("Rabbit caído")).doNothing().when(publisher).publicarCambioConfirmado(any());
        worker.publicarPendientes();
        verifyNoInteractions(mongo);
        worker.publicarPendientes();
        var captor = ArgumentCaptor.forClass(CambioEstadoDonacionEvent.class);
        verify(publisher, times(2)).publicarCambioConfirmado(captor.capture());
        assertEquals(captor.getAllValues().getFirst().eventId(), captor.getAllValues().getLast().eventId());
        assertEquals(2L, captor.getValue().registroDonacionId());
        assertEquals("LISTA_PARA_ENTREGAR", captor.getValue().estadoDonacion());
    }
}
