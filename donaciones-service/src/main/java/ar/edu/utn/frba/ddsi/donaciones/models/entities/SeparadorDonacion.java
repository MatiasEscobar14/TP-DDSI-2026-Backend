package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
                        .collect(Collectors.groupingBy(Bien::getSubCategoria, LinkedHashMap::new, Collectors.toList()));

        List<Donacion> donaciones = new ArrayList<>();

        // ESTADO (NUEVO / USADO) Y FECHA DE VENCIMIENTO
        // Los bienes sin estado o sin vencimiento quedan agrupados entre si (criterio nulo)
        bienesPorSubCategoria.forEach((subCategoria, bienes) -> {

            Map<CriterioSegmentacion, List<Bien>> bienesPorCriterio =
                    bienes.stream()
                            .collect(Collectors.groupingBy(CriterioSegmentacion::criterio, LinkedHashMap::new, Collectors.toList()));

            bienesPorCriterio.values().forEach(bienesGrupo ->
                    donaciones.add(
                            crearDonacion(
                                    registroDonacion,
                                    subCategoria,
                                    bienesGrupo
                            )
                    )
            );
        });

        registroDonacion.setDonaciones(donaciones);

        return donaciones;
    }

    // Clave de agrupacion dentro de una subcategoria. Al ser un record, admite valores nulos en sus campos.
    // El estado solo se tiene en cuenta en las categorias que lo requieren (Categoria.requiereEstado).
    private record CriterioSegmentacion(Boolean estaUsado, LocalDate fechaVencimiento) {

        static CriterioSegmentacion criterio(Bien bien) {
            Categoria categoria = bien.getSubCategoria() != null ? bien.getSubCategoria().getCategoria() : null;
            Boolean estado = categoria == null || categoria.isRequiereEstado() ? bien.getEstaUsado() : null;
            return new CriterioSegmentacion(estado, bien.getFechaVencimiento());
        }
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
