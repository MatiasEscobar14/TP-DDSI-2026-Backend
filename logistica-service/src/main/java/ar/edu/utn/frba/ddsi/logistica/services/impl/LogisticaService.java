package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dtos.input.UbicacionInputDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.CamionDTO;
import ar.edu.utn.frba.ddsi.logistica.dtos.output.UbicacionCamionDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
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
    public void recibirUbicacion(String camionIdOPatente, UbicacionInputDTO ubicacion) {
        // El dispositivo puede identificar al camión por su id de Mongo o por su patente
        Camion camion = camionRepo.findById(camionIdOPatente)
                .or(() -> camionRepo.findByPatente(camionIdOPatente))
                .or(() -> camionRepo.findByPatente(camionIdOPatente.trim().toUpperCase()))
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el camión con ID o patente: " + camionIdOPatente));
        // El topic usa siempre el id real, así el dashboard se suscribe igual que antes
        String camionId = camion.getId();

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