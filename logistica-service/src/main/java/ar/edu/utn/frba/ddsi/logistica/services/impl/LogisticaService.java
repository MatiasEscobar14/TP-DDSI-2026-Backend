package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.UbicacionCamionDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.IRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.ILogisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LogisticaService implements ILogisticaService {
    private final ICamionRepository camionRepo;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    private IRutaRepository rutaRepository;

    @Autowired
    public LogisticaService(ICamionRepository camionRepo,
                            SimpMessagingTemplate messagingTemplate) {
        this.camionRepo = camionRepo;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void recibirUbicacion(String camionId, UbicacionInputDTO ubicacion) {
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