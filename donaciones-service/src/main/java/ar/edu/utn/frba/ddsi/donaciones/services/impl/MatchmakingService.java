package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.ResultadoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.Matchmaking.procesoMatchmaking;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IDonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IEntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.IResultadoMatchmakingRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.interfaces.IMatchmakingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Transactional
@Service
@RequiredArgsConstructor
public class MatchmakingService implements IMatchmakingService {

    private final procesoMatchmaking matchmaking;
    private final IDonacionRepository donacionRepository; // Uso de la interfaz
    private final IEntidadBeneficiariaRepository entidadRepository;   // Uso de la interfaz
    private final IResultadoMatchmakingRepository resultadoMatchmakingRepository;

    @Scheduled(cron = "0 0 0 * * ?") // 12 de la noche diaria
    public void ejecutarMatchmakingDiario() {
        System.out.println("Cron activado (00:00 AM) - Ejecutando proceso diario...");

        List<EntidadBeneficiaria> entidades = entidadRepository.findAll();
        List<Donacion> donaciones = buscarDonacionesEnDeposito();

        if (donaciones.isEmpty()) return;

        for (Donacion d : donaciones) {
            List<Necesidad> necesidadesResultado = matchmaking.procesarDonacion(d, entidades);
            ResultadoMatchmaking resultadoActual = new ResultadoMatchmaking(d.getId(), necesidadesResultado);

            resultadoMatchmakingRepository.save(resultadoActual);
        }
    }

    public ResultadoMatchmaking obtenerMatchmakingParaDonacion(Long idDonacion) {
        // Buscamos usando el método correcto que filtra por el ID de la donación interna
        return resultadoMatchmakingRepository.findFirstByIdDonacionOrderByIdDesc(idDonacion)
                .orElseThrow(() -> new ResourceNotFoundException("El algoritmo aún no ha procesado la donación con ID: " + idDonacion));
    }
    private List<Donacion> buscarDonacionesEnDeposito(){
        return donacionRepository.findAll()
                .stream()
                .filter(d -> d.getEstado() == EstadoDonacion.EN_DEPOSITO)
                .toList();
    }

    public ResultadoMatchmaking procesarADemanda(Long idDonacion){
        Donacion donacion = donacionRepository.findById(idDonacion)
                .orElseThrow(()-> new ResourceNotFoundException("No se encontro la donacion con ID:" + idDonacion));

        List<EntidadBeneficiaria>entidades = entidadRepository.findAll();
        List <Necesidad> necesidadesResultado = matchmaking.procesarDonacion(donacion,entidades);

        ResultadoMatchmaking resultadoActual = new ResultadoMatchmaking(donacion.getId(),necesidadesResultado);

        return resultadoMatchmakingRepository.save(resultadoActual);
    }

}