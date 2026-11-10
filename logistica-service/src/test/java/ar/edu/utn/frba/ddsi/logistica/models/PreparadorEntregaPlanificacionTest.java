package ar.edu.utn.frba.ddsi.logistica.models;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.input.DonacionPlanificacionDTO.*;
import ar.edu.utn.frba.ddsi.logistica.services.impl.PreparadorEntregaPlanificacion;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PreparadorEntregaPlanificacionTest {
    private final PreparadorEntregaPlanificacion preparador = new PreparadorEntregaPlanificacion();
    private DonacionPlanificacionDTO dto(BienPlanificacionDTO... bienes) {
        return new DonacionPlanificacionDTO(1L, List.of(bienes), "Donante", "ASIGNACION_REALIZADA",
                new EntidadAsignadaPlanificacionDTO(1L, "Entidad", "CABA", "CABA", -34.6, -58.4, "Calle 123"));
    }

    @Test void convierteYSumaSinMultiplicarLosTotales() {
        var d = dto(new BienPlanificacionDTO(1L, "Arroz", "KILOGRAMO", 500, null, 2.0),
                new BienPlanificacionDTO(2L, "Harina", "GRAMO", 500, null, 0.1),
                new BienPlanificacionDTO(3L, "Muebles", "UNIDAD", 3, 90.0, 4.0));
        var delivery = preparador.mapearADeliveryDTO(d, "DON-1");
        assertEquals(590.5, delivery.WeightKg(), 0.0001);
        assertEquals(6.1, delivery.VolumeM3(), 0.0001);
        assertEquals("DON-1", delivery.deliveryCode());
        assertEquals("Calle 123", delivery.address());
    }

    @Test void noInventaVolumenNiPeso() {
        assertThrows(IllegalArgumentException.class, () -> preparador.mapearADeliveryDTO(
                dto(new BienPlanificacionDTO(1L, "Arroz", "KILOGRAMO", 500, null, null)), "DON-1"));
        assertThrows(IllegalArgumentException.class, () -> preparador.mapearADeliveryDTO(
                dto(new BienPlanificacionDTO(1L, "Ropa", "UNIDAD", 3, null, 1.0)), "DON-1"));
    }

    @Test void rechazaCoordenadasInvalidas() {
        var d = new DonacionPlanificacionDTO(1L, List.of(new BienPlanificacionDTO(1L, "Arroz", "KILOGRAMO", 1, null, 1.0)),
                "Donante", "ASIGNACION_REALIZADA", new EntidadAsignadaPlanificacionDTO(1L, "Entidad", null, null, Double.NaN, -58.4, "Calle"));
        assertThrows(IllegalArgumentException.class, () -> preparador.mapearADeliveryDTO(d, "DON-1"));
    }
}
