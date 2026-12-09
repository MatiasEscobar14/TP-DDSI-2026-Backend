package ar.edu.utn.frba.ddsi.donaciones.security;
import ar.edu.utn.frba.ddsi.donaciones.filters.LogisticaInternaFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;

class LogisticaInternaFilterTest {
    @Test void exigeCredencialDeServicioInclusoConConfiguracionVacia() throws Exception {
        var request = new MockHttpServletRequest("GET", "/donaciones-service/interno/donaciones/pendientes-planificacion");
        var response = new MockHttpServletResponse();
        new LogisticaInternaFilter("secreto").doFilter(request, response, new MockFilterChain());
        assertEquals(401, response.getStatus());
        request.addHeader("X-Service-Key", "secreto"); response = new MockHttpServletResponse();
        try {
            new LogisticaInternaFilter("secreto").doFilter(request, response, new MockFilterChain());
            assertEquals(200, response.getStatus());
            assertEquals("PLANIFICACION_INTERNA", SecurityContextHolder.getContext().getAuthentication().getAuthorities().iterator().next().getAuthority());
        } finally { SecurityContextHolder.clearContext(); }
        response = new MockHttpServletResponse();
        new LogisticaInternaFilter("").doFilter(request, response, new MockFilterChain());
        assertEquals(401, response.getStatus());
    }
}
