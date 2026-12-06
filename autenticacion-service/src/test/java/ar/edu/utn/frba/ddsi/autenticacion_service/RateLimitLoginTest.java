package ar.edu.utn.frba.ddsi.autenticacion_service;

import ar.edu.utn.frba.ddsi.common.ratelimit.RateLimitFilter;
import ar.edu.utn.frba.ddsi.common.ratelimit.RateLimitProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testea el RateLimitFilter de common-lib sin levantar el contexto de Spring
 * (el contexto completo necesita MySQL).
 */
class RateLimitLoginTest {

    private RateLimitFilter filtro;

    @BeforeEach
    void setUp() {
        RateLimitProperties props = new RateLimitProperties();
        props.setReglas(List.of(
                new RateLimitProperties.Regla("login", "POST", "/api/auth/login", 3, Duration.ofMinutes(1))
        ));
        filtro = new RateLimitFilter(props);
    }

    @Test
    void elCuartoLoginDevuelve429() throws Exception {
        for (int i = 0; i < 3; i++) {
            MockHttpServletResponse res = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();
            filtro.doFilter(login("1.1.1.1"), res, chain);

            assertNotEquals(429, res.getStatus());
            assertNotNull(chain.getRequest(), "la request debería haber pasado al siguiente filtro");
            assertEquals(String.valueOf(2 - i), res.getHeader("X-RateLimit-Remaining"));
        }

        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        filtro.doFilter(login("1.1.1.1"), res, chain);

        assertEquals(429, res.getStatus());
        assertNotNull(res.getHeader("Retry-After"));
        assertNull(chain.getRequest(), "la request bloqueada no debería llegar al controller");
    }

    @Test
    void otraIpTieneSuPropioLimite() throws Exception {
        for (int i = 0; i < 4; i++) {
            filtro.doFilter(login("1.1.1.1"), new MockHttpServletResponse(), new MockFilterChain());
        }

        MockHttpServletResponse res = new MockHttpServletResponse();
        filtro.doFilter(login("2.2.2.2"), res, new MockFilterChain());

        assertNotEquals(429, res.getStatus());
    }

    @Test
    void lasRutasExcluidasNoSeLimitan() throws Exception {
        for (int i = 0; i < 100; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("GET", "/error");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filtro.doFilter(req, res, new MockFilterChain());
            assertNotEquals(429, res.getStatus());
        }
    }

    private MockHttpServletRequest login(String ip) {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/auth/login");
        req.setRemoteAddr(ip);
        req.setContentType("application/json");
        req.setContent("{\"username\":\"x\",\"password\":\"y\"}".getBytes());
        return req;
    }
}
