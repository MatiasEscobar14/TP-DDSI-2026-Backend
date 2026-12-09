package ar.edu.utn.frba.ddsi.donaciones.services;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.*;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.DonacionesPlanificacionService;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DonacionesPlanificacionServiceTest {
    @Test void noInventaMedidasYEntregaContactosDeUnaDonacionElegible() {
        var donaciones = mock(IDonacionRepository.class); var registros = mock(IRegistroDonacionRepository.class);
        var medidas = mock(IMedidasLogisticasRepository.class);
        var service = new DonacionesPlanificacionService(donaciones, registros, medidas);
        var d = new Donacion(); d.setId(1L); d.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
        var h = new PersonaHumana(); h.setId(4L); h.setUsuarioId(6L); h.setNombre("Donante");
        h.setContactos(List.of(new Contacto("donante@example.test", TipoContacto.CORREO))); d.setDonanteHumano(h);
        var e = new EntidadBeneficiaria(); e.setId(8L); e.setUsuarioId(10L); e.setRazonSocial("Entidad");
        e.setUbicacion(new Ubicacion("AR", "Buenos Aires", "CABA", "1000", "Calle 123", "-34.6", "-58.4"));
        e.setContactosRepresentantes(List.of(new Contacto("entidad@example.test", TipoContacto.CORREO))); d.setEntidadAsignada(e);
        d.setBienes(List.of(new Bien("Silla", Unidad.UNIDAD, 2)));
        when(donaciones.findByEstado(EstadoDonacion.ASIGNACION_REALIZADA)).thenReturn(List.of(d));
        assertTrue(service.pendientes().isEmpty());
        var sinMedidas = service.pendientesAdministracion().getFirst();
        assertTrue(sinMedidas.medidasPendientes()); assertFalse(sinMedidas.elegibleParaPlanificacion());
        assertNull(sinMedidas.pesoTotalKg()); assertEquals(8L, sinMedidas.entidadBeneficiariaId());
        when(medidas.findById(1L)).thenReturn(Optional.of(new MedidasLogisticas(1L, 12.0, 0.8)));
        when(registros.findIdByDonacionId(1L)).thenReturn(Optional.of(3L));
        assertTrue(service.pendientesAdministracion().getFirst().elegibleParaPlanificacion());
        assertFalse(service.pendientesAdministracion().getFirst().medidasPendientes());
        var dto = service.pendientes().getFirst();
        assertEquals(12.0, dto.pesoTotalKg()); assertEquals(3L, dto.registroDonacionId());
        assertEquals(6L, dto.donanteUsuarioId()); assertEquals(10L, dto.entidadAsignada().usuarioId());
        assertEquals("entidad@example.test", dto.entidadAsignada().contactos().getFirst().contacto());
        e.getUbicacion().setLatitud("NaN"); assertTrue(service.pendientes().isEmpty());
        assertFalse(service.pendientesAdministracion().getFirst().elegibleParaPlanificacion());
        assertEquals(1, service.pendientesAdministracion().size());
    }
    @Test void medidasInvalidasSeRechazan() {
        for (Double n : Arrays.asList(null, 0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY))
            assertThrows(IllegalArgumentException.class, () -> new MedidasLogisticas(1L, n, 1.0));
    }
}
