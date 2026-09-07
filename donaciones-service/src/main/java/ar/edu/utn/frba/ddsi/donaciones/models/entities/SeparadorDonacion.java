package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@NoArgsConstructor
@Component
public class SeparadorDonacion {

    public List<Donacion> separar(RegistroDonacion registroDonacion) {

        // SUBCATEGORIA
        Map<SubCategoria, List<Bien>> bienesPorSubCategoria =
                registroDonacion.getBienes()
                        .stream()
                        .collect(Collectors.groupingBy(Bien::getSubCategoria));

        List<Donacion> donaciones = new ArrayList<>();

        // FECHA DE VENCIMIENTO
        bienesPorSubCategoria.forEach((subCategoria, bienes) -> {

            Map<LocalDate, List<Bien>> bienesPorVencimiento =
                    bienes.stream()
                            .filter(bien -> bien.getFechaVencimiento() != null)
                            .collect(Collectors.groupingBy(Bien::getFechaVencimiento));

            // NO PERECEDEROS
            List<Bien> bienesNoPerecederos =
                    bienes.stream()
                            .filter(bien -> bien.getFechaVencimiento() == null)
                            .toList();

            if (!bienesNoPerecederos.isEmpty()) {
                donaciones.add(
                        crearDonacion(
                                registroDonacion,
                                subCategoria,
                                bienesNoPerecederos
                        )
                );
            }

            // BIENES PERECEDEROS AGRUPADOS POR VENCIMIENTO
            bienesPorVencimiento.forEach((fechaVencimiento, bienesGrupo) -> {

                donaciones.add(
                        crearDonacion(
                                registroDonacion,
                                subCategoria,
                                bienesGrupo
                        )
                );
            });
        });

        registroDonacion.setDonaciones(donaciones);

        return donaciones;
    }

    private Donacion crearDonacion(
            RegistroDonacion registroDonacion,
            SubCategoria subCategoria,
            List<Bien> bienes) {

        Donacion donacion = new Donacion();

        donacion.setBienes(bienes);
        bienes.forEach(bien -> bien.setDonacion(donacion));
        donacion.setSubCategoria(subCategoria);
        donacion.setDescripcion(registroDonacion.getDescripcion());
        donacion.setDonanteHumano(registroDonacion.getDonanteHumano());
        donacion.setDonanteJuridico(registroDonacion.getDonanteJuridico());
        donacion.setFechaCreacion(registroDonacion.getFechaCreacion());
        donacion.setFechaUltimaModificacion(registroDonacion.getFechaUltimaModificacion());

        return donacion;
    }
}
