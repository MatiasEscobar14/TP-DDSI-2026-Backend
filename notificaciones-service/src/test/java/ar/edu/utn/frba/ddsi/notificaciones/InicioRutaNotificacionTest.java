package ar.edu.utn.frba.ddsi.notificaciones;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificador.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.INotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.impl.EventoService;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InicioRutaNotificacionTest {
    @Test void reintentoDelMismoEventoNoRepiteDestinatariosYConservaMapa() {
        var repo = mock(INotificacionRepository.class); var correo = mock(Notificador.class);
        var servicio = new EventoService(correo, mock(Notificador.class), mock(Notificador.class), repo, 3, "", "", "");
        Map<String, Notificacion> persistidas = new HashMap<>();
        when(repo.existsByClaveEventoDestinatario(anyString())).thenAnswer(i -> persistidas.containsKey(i.getArgument(0)));
        when(repo.saveAndFlush(any())).thenAnswer(i -> { Notificacion n = i.getArgument(0); persistidas.put(n.getClaveEventoDestinatario(), n); return n; });
        var contactoDonante = List.of(new ContactoDTO("CORREO", "donante@example.test", true));
        var contactoEntidad = List.of(new ContactoDTO("CORREO", "entidad@example.test", true));
        var evento = new InicioRutaEvent(List.of(new DonanteEvent("Donante", contactoDonante, 1L)),
                List.of(new EntidadEvent("Entidad", contactoEntidad, 2L)), "https://front.test/mapa?rutaId=r1", "inicio:r1");
        servicio.serNotificadoPorInicioRuta(evento); servicio.serNotificadoPorInicioRuta(evento);
        assertEquals(2, persistidas.size());
        assertTrue(persistidas.values().stream().allMatch(n -> n.getMensaje().contains(evento.getLinkMapa())));
        verify(correo, times(2)).notificarUsuario(any());
    }
}
