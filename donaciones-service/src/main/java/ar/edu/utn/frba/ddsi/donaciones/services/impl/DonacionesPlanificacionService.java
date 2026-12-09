package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionParaPlanificacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionParaPlanificacionDTO.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DonacionesPlanificacionService {
    private final IDonacionRepository donaciones;
    private final IRegistroDonacionRepository registros;
    private final IMedidasLogisticasRepository medidas;

    @Transactional
    public void registrarMedidas(Long id, Double peso, Double volumen) {
        var d = donaciones.findById(id).orElseThrow(() -> new ResourceNotFoundException("Donación inexistente"));
        if (d.getEstado() != EstadoDonacion.EN_DEPOSITO && d.getEstado() != EstadoDonacion.ASIGNACION_REALIZADA)
            throw new IllegalArgumentException("Solo se pueden medir donaciones aún no planificadas");
        medidas.save(new MedidasLogisticas(id, peso, volumen));
    }

    public List<DonacionParaPlanificacionDTO> pendientes() {
        return donaciones.findByEstado(EstadoDonacion.ASIGNACION_REALIZADA).stream()
                .map(this::mapear).filter(Objects::nonNull).toList();
    }

    public List<ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionPendienteLogisticaDTO> pendientesAdministracion() {
        return donaciones.findByEstado(EstadoDonacion.ASIGNACION_REALIZADA).stream().map(d -> {
            var m = medidas.findById(d.getId()).orElse(null);
            var e = d.getEntidadAsignada();
            var registroId = registros.findIdByDonacionId(d.getId()).orElse(null);
            return new ar.edu.utn.frba.ddsi.donaciones.dto.output.DonacionPendienteLogisticaDTO(
                    d.getId(), d.getDescripcion(), e == null ? null : e.getId(), e == null ? null : e.getRazonSocial(),
                    d.getEstado().name(), m == null ? null : m.getPesoTotalKg(), m == null ? null : m.getVolumenTotalM3(),
                    m == null, ElegibilidadPlanificacion.esElegible(d, m, registroId));
        }).toList();
    }

    private DonacionParaPlanificacionDTO mapear(Donacion d) {
        var m = medidas.findById(d.getId()).orElse(null);
        var e = d.getEntidadAsignada();
        Long registroId = registros.findIdByDonacionId(d.getId()).orElse(null);
        if (!ElegibilidadPlanificacion.esElegible(d, m, registroId)) return null;
        var u = e.getUbicacion();
        Double lat = ElegibilidadPlanificacion.coordenada(u.getLatitud(), 90);
        Double lon = ElegibilidadPlanificacion.coordenada(u.getLongitud(), 180);
        var h = d.getDonanteHumano();
        var j = d.getDonanteJuridico();
        var contactos = contactos(h != null ? h.getContactos() : j.getContactos());
        var contactosEntidad = contactos(e.getContactosRepresentantes());
        return new DonacionParaPlanificacionDTO(d.getId(), registroId, h != null ? h.getId() : j.getId(),
                h != null ? h.getUsuarioId() : j.getUsuarioId(), h != null ? h.getNombreCompleto() : j.getRazonSocial(),
                d.getEstado().name(), d.getBienes().stream().map(b -> new DonacionParaPlanificacionDTO.Bien(
                b.getId(), b.getDescripcion(), b.getUnidad().name(), b.getCantidad())).toList(),
                new Destino(e.getId(), e.getUsuarioId(), e.getRazonSocial(), u.getCiudad(), u.getProvincia(),
                        lat, lon, u.getDireccion(), contactosEntidad), contactos, m.getPesoTotalKg(), m.getVolumenTotalM3());
    }

    private List<DonacionParaPlanificacionDTO.Contacto> contactos(List<ar.edu.utn.frba.ddsi.donaciones.models.entities.Contacto> origen) {
        if (origen == null) return List.of();
        return origen.stream().filter(c -> c != null && c.getTipoContacto() != null && c.getDetalle() != null && !c.getDetalle().isBlank())
                .map(c -> new DonacionParaPlanificacionDTO.Contacto(c.getTipoContacto().name(), c.getDetalle(), c.getEsPredeterminado())).toList();
    }


}
