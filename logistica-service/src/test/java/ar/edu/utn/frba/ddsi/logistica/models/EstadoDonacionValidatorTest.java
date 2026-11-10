package ar.edu.utn.frba.ddsi.logistica.models;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoDonacionValidator;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.Set;
import static ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion.*;
import static org.junit.jupiter.api.Assertions.*;

class EstadoDonacionValidatorTest {
    @Test void validaTodasLasCombinacionesDeEstados() {
        Map<EstadoDonacion, Set<EstadoDonacion>> permitidas = Map.of(
                EN_DEPOSITO, Set.of(ASIGNACION_REALIZADA, VENCIDA),
                ASIGNACION_REALIZADA, Set.of(LISTA_PARA_ENTREGAR),
                LISTA_PARA_ENTREGAR, Set.of(EN_TRASLADO),
                EN_TRASLADO, Set.of(ENTREGADA, ENTREGA_FALLIDA),
                ENTREGA_FALLIDA, Set.of(EN_DEPOSITO));
        for (EstadoDonacion actual : EstadoDonacion.values()) {
            for (EstadoDonacion nuevo : EstadoDonacion.values()) {
                assertEquals(permitidas.getOrDefault(actual, Set.of()).contains(nuevo),
                        EstadoDonacionValidator.esTransicionValida(actual, nuevo), actual + " -> " + nuevo);
            }
        }
    }

    @Test void rechazaEstadosNulos() {
        assertFalse(EstadoDonacionValidator.esTransicionValida(null, EN_DEPOSITO));
        assertFalse(EstadoDonacionValidator.esTransicionValida(EN_DEPOSITO, null));
    }
}
