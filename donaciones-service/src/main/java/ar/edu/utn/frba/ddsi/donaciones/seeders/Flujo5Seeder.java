package ar.edu.utn.frba.ddsi.donaciones.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.*;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.enums.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.interfaces.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Precondiciones del Flujo 5; no ejecuta planificación ni publica eventos. */
@Component
@RequiredArgsConstructor
public class Flujo5Seeder {
    private final IDonacionRepository donaciones;
    private final IRegistroDonacionRepository registros;
    private final IMedidasLogisticasRepository medidas;
    private final IPersonaHumanaRepository personas;
    private final IEntidadBeneficiariaRepository entidades;
    private final ISubCategoriaRepository subcategorias;

    @Transactional
    public void seed() {
        // IDs de donante compartidos con Incentivos, diferentes de los usuarioId de Autenticación.
        var juan = donante(1L, 2L);
        var carlos = donante(2L, 3L);
        var comedor = entidad(6L);
        var escuela = entidad(7L);
        var arroz = subcategorias.findAll().stream().filter(s -> "Arroz".equals(s.getNombre()))
                .findFirst().orElseThrow();
        if (!Long.valueOf(3L).equals(arroz.getId()) || !Long.valueOf(2L).equals(arroz.getCategoria().getId()))
            throw new IllegalStateException("Flujo 5: catálogo Arroz/Alimentos incompatible con Incentivos");
        var existentes = donaciones.findAll();
        for (int i = 1; i <= 5; i++) {
            String descripcion = "Flujo 5 - Arroz para entrega " + String.format("%02d", i);
            // No duplica ni retrocede donaciones que ya participaron de la demostración.
            if (existentes.stream().anyMatch(d -> descripcion.equals(d.getDescripcion()))) continue;
            var donante = i % 2 == 1 ? juan : carlos;
            var destino = i <= 3 ? comedor : escuela;
            var ahora = LocalDateTime.now();
            var d = new Donacion();
            d.setDescripcion(descripcion);
            d.setSubCategoria(arroz);
            d.setDonanteHumano(donante);
            d.setEntidadAsignada(destino);
            d.setEstado(EstadoDonacion.ASIGNACION_REALIZADA);
            d.setFechaCreacion(ahora);
            d.setFechaUltimaModificacion(ahora);
            var bien = new Bien("Paquetes de arroz de 1 kg", Unidad.UNIDAD, 300);
            bien.setSubCategoria(arroz);
            bien.setFechaVencimiento(LocalDate.now().plusYears(1));
            bien.setDonacion(d);
            d.setBienes(new ArrayList<>(List.of(bien)));
            donaciones.save(d);

            var registro = new RegistroDonacion(descripcion);
            registro.setDonanteHumano(donante);
            registro.setEntidadBeneficiaria(destino);
            registro.setFechaCreacion(ahora);
            registro.setFechaUltimaModificacion(ahora);
            registro.getDonaciones().add(d);
            registros.saveAndFlush(registro);
            var medida = new MedidasLogisticas(d.getId(), 300.0, 2.0);
            medidas.save(medida);
            if (!ElegibilidadPlanificacion.esElegible(d, medida, registros.findIdByDonacionId(d.getId()).orElse(null)))
                throw new IllegalStateException("Flujo 5: donación no elegible: " + descripcion);
        }
    }

    private PersonaHumana donante(Long id, Long usuarioId) {
        var persona = personas.findById(id).orElseThrow();
        if (!usuarioId.equals(persona.getUsuarioId()))
            throw new IllegalStateException("Flujo 5: usuarioId inconsistente para donante " + id);
        return persona;
    }

    private EntidadBeneficiaria entidad(Long usuarioId) {
        return entidades.findAll().stream().filter(e -> usuarioId.equals(e.getUsuarioId()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Flujo 5: falta entidad del usuario " + usuarioId));
    }
}
