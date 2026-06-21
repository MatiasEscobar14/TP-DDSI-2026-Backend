package ar.edu.utn.frba.ddsi.logistica.models.entites.adapters;

import ar.edu.utn.frba.ddsi.logistica.dtos.RutaExternaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoEntrega;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;
/*
@Component
public class AdapterGeneradorRutas implements IGeneradorRutas{
    private AdaptadoGenerador adaptadoGenerador;

    public AdapterGeneradorRutas(AdaptadoGenerador adaptadoGenerador){
        this.adaptadoGenerador = adaptadoGenerador;
    }
    @Override
    public List<Ruta> planificar(List<Donacion> donaciones, List<Camion> camiones){

        List<Long> idsDonaciones = donaciones.stream()
                .map(Donacion::getIdDonacion)
                .toList();

        List<Long> idsCamiones = camiones.stream()
                .map(Camion::getIdCamion)
                .toList();

        List<RutaExternaDTO> resultados = adaptadoGenerador.generarRuta(idsDonaciones,idsCamiones);

        return resultados.stream()
                .map(this::mapearARuta)
                .toList();

    }
    private Ruta mapearARuta(RutaExternaDTO dto) {
        Ruta ruta = new Ruta();

        Camion camion = camionRepo.findById(dto.getIdCamion())
                .orElseThrow(() -> new RuntimeException("Camión no encontrado"));
        ruta.setCamionAsignado(camion);

        // 2. Mapear destinos a Entregas
        List<Entrega> entregas = dto.getDestinos().stream().map(destinoDTO -> {
            Entrega entrega = new Entrega();
            entrega.setDestino(entidadRepo.findById(destinoDTO.getIdEntidadBeneficiaria())
                    .orElseThrow(() -> new RuntimeException("Entidad no encontrada")));
            entrega.setCamion(camion);
            entrega.setEstado(EstadoEntrega.PENDIENTE);
            return entrega;
        }).toList();

        ruta.setEntregas(entregas);
        ruta.setEnCurso(false);

        return ruta;
    }
}
*/