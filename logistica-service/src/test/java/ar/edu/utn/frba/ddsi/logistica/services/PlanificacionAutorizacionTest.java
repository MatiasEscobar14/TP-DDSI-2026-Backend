package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.controllers.PlanificacionController;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.EjecucionPlanificacion;
import ar.edu.utn.frba.ddsi.logistica.services.impl.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlanificacionAutorizacionTest {
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean EjecutarPlanificacionService ejecucion() { return mock(EjecutarPlanificacionService.class); }
        @Bean PlanificacionController controller(EjecutarPlanificacionService ejecucion) {
            return new PlanificacionController(mock(ResultadoPlanificacionService.class), ejecucion, mock(ExclusionPlanificacion.class));
        }
    }
    @Test void metodoRealExigeAdminYDevuelve202ConLocation() {
        try (var context = new AnnotationConfigApplicationContext(Config.class)) {
            var controller = context.getBean(PlanificacionController.class);
            var servicio = context.getBean(EjecutarPlanificacionService.class);
            SecurityContextHolder.clearContext();
            assertThrows(org.springframework.security.authentication.AuthenticationCredentialsNotFoundException.class, () -> controller.ejecutar(null));
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("donante", null,
                    List.of(new SimpleGrantedAuthority("ROLE_DONANTE_HUMANO"))));
            assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> controller.ejecutar(null));
            verifyNoInteractions(servicio);
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("admin", null,
                    List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            var e = new EjecucionPlanificacion(); e.setId("ejecucion-1"); when(servicio.solicitar()).thenReturn(e);
            var respuesta = controller.ejecutar(null);
            assertEquals(202, respuesta.getStatusCode().value());
            assertTrue(respuesta.getHeaders().getLocation().toString().endsWith("/ejecuciones/ejecucion-1"));
        } finally { SecurityContextHolder.clearContext(); }
    }
}
