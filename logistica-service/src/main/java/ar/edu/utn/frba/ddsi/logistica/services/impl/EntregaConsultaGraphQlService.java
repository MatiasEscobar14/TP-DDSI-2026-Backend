package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.EntregaFiltroDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IEntregaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntregaConsultaGraphQlService {

    private final IEntregaRepository entregaRepository;

    public List<EntregaFiltroDTO> buscarEntregas(
            String estado,
            String patenteCamion,
            String rutaId) {

        return entregaRepository.findAll().stream()
                .filter(e -> estado == null || estado.isBlank()
                        || (e.getEstado() != null && e.getEstado().name().equalsIgnoreCase(estado.trim())))
                .filter(e -> rutaId == null || rutaId.isBlank()
                        || rutaId.trim().equals(e.getRutaId()))
                .filter(e -> patenteCamion == null || patenteCamion.isBlank()
                        || coincidePatente(e, patenteCamion.trim()))
                .map(this::mapearADTO)
                .toList();
    }

    private boolean coincidePatente(Entrega e, String patenteBuscada) {
        Camion camion = e.getCamionResponsable();
        return camion != null
                && camion.getPatente() != null
                && camion.getPatente().equalsIgnoreCase(patenteBuscada);
    }

    private EntregaFiltroDTO mapearADTO(Entrega e) {
        Camion camion = e.getCamionResponsable();
        String patente = camion != null ? camion.getPatente() : null;
        String conductor = camion != null ? camion.getConductor() : null;
        double peso = e.getDonacion() != null ? e.getDonacion().calcularPesoTotalKg() : 0.0;
        String estadoStr = e.getEstado() != null ? e.getEstado().name() : "SIN_ESTADO";

        return new EntregaFiltroDTO(
                e.getId(),
                estadoStr,
                e.getRutaId(),
                e.getOrdenParada(),
                patente,
                conductor,
                peso
        );
    }
}