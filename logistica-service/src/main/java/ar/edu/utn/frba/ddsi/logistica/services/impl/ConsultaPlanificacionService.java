package ar.edu.utn.frba.ddsi.logistica.services.impl;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.*;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.*;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.*;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ConsultaPlanificacionService {
    private final IEjecucionPlanificacionRepository ejecuciones;
    private final IPlanificacionRutasRepository solicitudes;
    private final IRutaRepository rutas;
    private final IEntregaRepository entregas;

    public SolicitudPlanificacionDTO solicitud(String id) {
        return toDTO(solicitudes.findById(id).orElseThrow(() -> new ResourceNotFoundException("Solicitud inexistente")));
    }
    public EjecucionPlanificacionDTO ejecucion(String id) {
        var ejecucion = ejecuciones.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ejecución inexistente"));
        var planes = solicitudes.findByEjecucionId(id);
        var detalles = planes.stream().map(this::toDTO).toList();
        var incluidas = detalles.stream().flatMap(d -> java.util.stream.Stream.concat(
                d.donacionesAsignadas().stream(), d.donacionesPendientes().stream()))
                .map(SolicitudPlanificacionDTO.DonacionResultado::idDonacion).filter(Objects::nonNull).toList();
        String estado = ResumenPlanificacion.estado(ejecucion, planes);
        return new EjecucionPlanificacionDTO(ejecucion, estado, ResumenPlanificacion.finalizada(estado), !ejecucion.getDonacionIds().isEmpty(), detalles,
                ResumenPlanificacion.donacionesSinSolicitud(ejecucion, incluidas));
    }
    private SolicitudPlanificacionDTO toDTO(PlanificacionRutas solicitud) {
        var generadas = rutas.findByPlanificacionId(solicitud.getId());
        var asignadas = ResumenPlanificacion.entregasAsignadas(solicitud, generadas);
        var pendientes = ResumenPlanificacion.entregasPendientes(solicitud, asignadas);
        return new SolicitudPlanificacionDTO(solicitud.getId(), solicitud.getEjecucionId(), solicitud.getEstado(),
                ResumenPlanificacion.finalizada(solicitud), solicitud.getUltimoError(), generadas.stream().map(Ruta::getId).toList(),
                asignadas.stream().map(this::donacion).toList(), pendientes.stream().map(this::donacion).toList());
    }
    private SolicitudPlanificacionDTO.DonacionResultado donacion(String entregaId) {
        Long id = entregas.findById(entregaId).map(e -> e.getDonacion() == null ? e.getIdDonacion() : e.getDonacion().getIdDonacion()).orElse(null);
        return new SolicitudPlanificacionDTO.DonacionResultado(entregaId, id);
    }
}
