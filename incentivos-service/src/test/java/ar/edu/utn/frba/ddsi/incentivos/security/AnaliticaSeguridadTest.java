package ar.edu.utn.frba.ddsi.incentivos.security;

import ar.edu.utn.frba.ddsi.incentivos.controllers.RankingsController;
import ar.edu.utn.frba.ddsi.incentivos.services.incentivos.IncentivosService;
import ar.edu.utn.frba.ddsi.incentivos.services.analitica.RankingService;
import ar.edu.utn.frba.ddsi.incentivos.repositories.donante.IDonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria.Colaborador;
import ar.edu.utn.frba.ddsi.incentivos.models.analitica.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import java.util.*;
import java.time.LocalDateTime;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AnaliticaSeguridadTest {
    @Configuration
    @EnableMethodSecurity(proxyTargetClass = true)
    static class Seguridad {}

    @Test void validaPropietarioConUsuarioIdYRestringeGeneracionAlAdministrador() {
        var donantes = mock(IDonanteRepository.class);
        var rankings = mock(RankingService.class);
        when(donantes.existsByIdAndUsuarioId(1L, 2L)).thenReturn(true);
        when(donantes.findById(1L)).thenReturn(Optional.of(new Donante(1L, new Colaborador())));
        when(rankings.calcularActual()).thenReturn(RankingMensual.generar(new Periodo(2026, 1), List.of(), LocalDateTime.now()));
        try (var context = new AnnotationConfigApplicationContext()) {
            context.register(Seguridad.class);
            context.registerBean("accesoEstadisticas", AccesoEstadisticas.class, () -> new AccesoEstadisticas(donantes));
            context.registerBean(IncentivosService.class, () -> new IncentivosService(donantes,
                    null, null, null, null, null, null, null, null, null, rankings));
            context.registerBean(RankingsController.class, () -> new RankingsController(rankings));
            context.refresh();
            var service = context.getBean(IncentivosService.class);
            var controller = context.getBean(RankingsController.class);
            autenticar(2L, "DONANTE_HUMANO");
            assertEquals(0, service.obtenerMetricas(1L).getTotalDonacionesHistoricas());
            assertThrows(AccessDeniedException.class, () -> service.obtenerMetricas(2L));
            assertThrows(AccessDeniedException.class, () -> controller.generar(2025, 12));
            autenticar(2L, "ENTIDAD_BENEFICIARIA");
            assertThrows(AccessDeniedException.class, () -> service.obtenerMetricas(1L));
            autenticar(1L, "ADMIN");
            controller.generar(2025, 12);
            verify(rankings).generar(new Periodo(2025, 12));
            SecurityContextHolder.clearContext();
            assertThrows(org.springframework.security.authentication.AuthenticationCredentialsNotFoundException.class,
                    () -> service.obtenerMetricas(1L));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
    private void autenticar(Long id, String rol) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new UsuarioToken(id, "usuario"), null, List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }
}
