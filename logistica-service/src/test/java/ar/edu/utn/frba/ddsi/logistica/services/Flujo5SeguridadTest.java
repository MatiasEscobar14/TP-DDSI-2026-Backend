package ar.edu.utn.frba.ddsi.logistica.services;
import ar.edu.utn.frba.ddsi.logistica.services.impl.*;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Flujo5SeguridadTest {
    @Test void soloElChoferAsignadoPuedeIniciarSinSuplantarIdentidad() {
        var rutas = mock(IRutaRepository.class); var camiones = mock(ICamionRepository.class);
        var acceso = new AccesoRuta(rutas, camiones);
        Camion c = new Camion(); c.setId("c"); c.asignarConductor("chofer1");
        Ruta r = new Ruta(c); r.setId("r");
        when(rutas.findById("r")).thenReturn(Optional.of(r));
        when(camiones.findById("c")).thenReturn(Optional.of(c));
        var chofer = new UsernamePasswordAuthenticationToken("chofer1", null, List.of(new SimpleGrantedAuthority("ROLE_CHOFER")));
        assertDoesNotThrow(() -> acceso.validarInicio("r", "chofer1", chofer));
        assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> acceso.validarInicio("r", "chofer2", chofer));
        var otro = new UsernamePasswordAuthenticationToken("chofer2", null, chofer.getAuthorities());
        assertFalse(acceso.puedeConsultar("r", otro));
        assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> acceso.validarInicio("r", "chofer2", otro));
    }
    @Test void enlaceRequiereConfiguracionRealYCodificaIdentificador() {
        assertThrows(IllegalStateException.class, () -> new EnlaceSeguimiento("").paraRuta("ruta"));
        assertEquals("https://front.test/seguimiento?rutaId=plan%3Aruta", new EnlaceSeguimiento("https://front.test/seguimiento?rutaId={rutaId}").paraRuta("plan:ruta"));
        assertThrows(IllegalStateException.class, () -> new EnlaceSeguimiento("javascript:{rutaId}").paraRuta("ruta"));
    }
}
