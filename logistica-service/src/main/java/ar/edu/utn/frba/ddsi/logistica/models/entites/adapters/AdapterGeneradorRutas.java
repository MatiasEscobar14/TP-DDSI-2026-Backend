package ar.edu.utn.frba.ddsi.logistica.models.entites.adapters;

import ar.edu.utn.frba.ddsi.logistica.dtos.output.RutaExternaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Camion;

import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Ruta;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class AdapterGeneradorRutas implements IGeneradorRutas {
    private final AdaptadoGenerador adaptadoGenerador;

    public AdapterGeneradorRutas(AdaptadoGenerador adaptadoGenerador) {
        this.adaptadoGenerador = adaptadoGenerador;
    }

    @Override
    public List<Ruta> planificar(List<Donacion> donaciones, List<Camion> camiones) {
        // 1. Mapear donaciones a IDs
        List<Long> idsDonaciones = donaciones.stream()
                .map(Donacion::getIdDonacion) // Asegúrate de tener este getter
                .toList();

        // 2. Mapear camiones a IDs
        List<Long> idsCamiones = camiones.stream()
                .map(Camion::getIdCamion)   // Asegúrate de tener este getter
                .toList();

        // 3. Llamar al adaptado con los IDs
        List<RutaExternaDTO> resultados = adaptadoGenerador.generarRuta(idsDonaciones, idsCamiones);

        // 4. Aquí convertirías el DTO de vuelta a tus objetos 'Ruta'
        return new ArrayList<>();
    }
}
