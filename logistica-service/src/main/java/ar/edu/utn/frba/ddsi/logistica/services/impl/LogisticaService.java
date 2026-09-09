package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.UbicacionCamionDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.UbicacionCamion;
import ar.edu.utn.frba.ddsi.logistica.repositories.interfaces.ICamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.interfaces.ILogisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
@Service
public class LogisticaService implements ILogisticaService {
    private final ICamionRepository camionRepo;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public LogisticaService(ICamionRepository camionRepo,
                            SimpMessagingTemplate messagingTemplate) {
        this.camionRepo = camionRepo;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void recibirUbicacion(String camionId, UbicacionInputDTO ubicacion) { // Cambiado a String
        Camion camion = camionRepo.findById(camionId) // Ahora funciona perfecto con el findById de Mongo
                .orElseThrow(() -> new RuntimeException("No se encontró el camión con ID: " + camionId));

        UbicacionCamion ubicacionActual = new UbicacionCamion(
                ubicacion.direccion(),
                ubicacion.latitud(),
                ubicacion.longitud(),
                LocalDateTime.now());
        camion.setUbicacionActual(ubicacionActual);
        camionRepo.save(camion);

        UbicacionCamionDTO mensaje = new UbicacionCamionDTO(
                camionId, // Pasa el String del ID al DTO del mensaje
                ubicacionActual.getDireccion(),
                ubicacionActual.getLatitud(),
                ubicacionActual.getLongitud(),
                ubicacionActual.getFechaHora());

        messagingTemplate.convertAndSend("/topic/camiones/" + camionId + "/ubicacion", mensaje);
    }
}