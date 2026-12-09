package ar.edu.utn.frba.ddsi.logistica.exception;

import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.seeders.DataSeeder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = GlobalExceptionHandlerContextTest.Aplicacion.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.mongodb.uri=mongodb://localhost:1/handler_context_test?serverSelectionTimeoutMS=100&connectTimeoutMS=100",
        "spring.data.mongodb.uri=mongodb://localhost:1/handler_context_test?serverSelectionTimeoutMS=100&connectTimeoutMS=100"
})
@Import(GlobalExceptionHandlerContextTest.ErroresController.class)
@org.springframework.test.context.ActiveProfiles("handler-context-test")
class GlobalExceptionHandlerContextTest {
    // Mismos componentes productivos; excluye configuraciones @Configuration de otros tests.
    @org.springframework.context.annotation.Configuration
    @org.springframework.context.annotation.Profile("handler-context-test")
    @org.springframework.boot.autoconfigure.AutoConfigurationPackage(basePackages = "ar.edu.utn.frba.ddsi.logistica")
    @org.springframework.boot.autoconfigure.EnableAutoConfiguration
    @org.springframework.scheduling.annotation.EnableScheduling
    @org.springframework.scheduling.annotation.EnableAsync
    @org.springframework.context.annotation.ComponentScan(
            basePackages = {"ar.edu.utn.frba.ddsi.logistica", "ar.edu.utn.frba.ddsi.common"},
            excludeFilters = {
                @org.springframework.context.annotation.ComponentScan.Filter(type = org.springframework.context.annotation.FilterType.REGEX, pattern = ".*Test.*"),
                @org.springframework.context.annotation.ComponentScan.Filter(type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE,
                        classes = ar.edu.utn.frba.ddsi.logistica.LogisticaServiceApplication.class)
            })
    static class Aplicacion {}

    @Autowired WebApplicationContext context;
    // Arranca la aplicación completa, sin reinicializar Mongo ni ejecutar trabajos externos.
    @MockitoBean DataSeeder seeder;
    @MockitoBean TaskScheduler scheduler;

    @Test void contextoArrancaYConservaAmbosFormatos404() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/test/errores/ausente").accept("application/json"))
                .andExpect(status().isNotFound()).andExpect(content().json("{\"mensaje\":\"No encontrado\"}"));
        mvc.perform(get("/test/errores/ausente").accept("text/plain"))
                .andExpect(status().isNotFound()).andExpect(content().string("No encontrado"))
                .andExpect(content().contentTypeCompatibleWith("text/plain"));
        mvc.perform(get("/test/errores/ausente"))
                .andExpect(status().isNotFound()).andExpect(content().json("{\"mensaje\":\"No encontrado\"}"));
        mvc.perform(get("/test/errores/ausente").accept("*/*"))
                .andExpect(status().isNotFound()).andExpect(content().json("{\"mensaje\":\"No encontrado\"}"));
    }

    @Test void conservaLosDemasContratosDeErrores() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/test/errores/prohibido")).andExpect(status().isForbidden()).andExpect(content().string("Sin permiso"));
        mvc.perform(get("/test/errores/argumento")).andExpect(status().isBadRequest()).andExpect(content().string("Argumento inválido"));
        mvc.perform(get("/test/errores/negocio")).andExpect(status().isBadRequest()).andExpect(content().string("Operación inválida"));
        mvc.perform(get("/test/errores/conflicto")).andExpect(status().isConflict()).andExpect(content().string("Conflicto"));
        mvc.perform(post("/test/errores/validacion").contentType("application/json").content("{\"nombre\":\"\"}"))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$[0].campo").value("nombre"))
                .andExpect(jsonPath("$[0].mensaje").value("Nombre requerido"));
    }

    @RestController
    static class ErroresController {
        @GetMapping("/test/errores/{tipo}")
        String error(@PathVariable("tipo") String tipo) {
            throw switch (tipo) {
                case "prohibido" -> new AccessDeniedException("Sin permiso");
                case "argumento" -> new IllegalArgumentException("Argumento inválido");
                case "negocio" -> new BusinessException("Operación inválida");
                case "conflicto" -> new IllegalStateException("Conflicto");
                default -> new ResourceNotFoundException("No encontrado");
            };
        }
        record Entrada(@NotBlank(message = "Nombre requerido") String nombre) {}
        @PostMapping("/test/errores/validacion")
        void validar(@Valid @RequestBody Entrada entrada) {}
    }
}
