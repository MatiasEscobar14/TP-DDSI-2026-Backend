package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.services.interfaces.ILogisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class LogisticaService {
    private final CamionRepository camionRepo;
    private final ICamionMapper mapper; // Inyectamos el Mapper

    @Autowired
    public LogisticaService(CamionRepository camionRepo, ICamionMapper mapper) {
        this.camionRepo = camionRepo;
        this.mapper = mapper;
    }

    @Override
    public void recibirUbicacion(Long camionId, UbicacionInputDTO ubicacion) {
        Camion camion = camionRepo.findById(camionId)
                .orElseThrow(() -> new RuntimeException("No se encontró el camión con ID: " + camionId));

        UbicacionCamion ubicacionActual = new UbicacionCamion(
                ubicacion.direccion(),
                ubicacion.latitud(),
                ubicacion.longitud(),
                LocalDateTime.now());
        camion.setUbicacionActual(ubicacionActual);
        camionRepo.save(camion);

        UbicacionCamionDTO mensaje = new UbicacionCamionDTO(
                camionId,
                ubicacionActual.getDireccion(),
                ubicacionActual.getLatitud(),
                ubicacionActual.getLongitud(),
                ubicacionActual.getFechaHora());

        messagingTemplate.convertAndSend("/topic/camiones/" + camionId + "/ubicacion", mensaje);
    }
}