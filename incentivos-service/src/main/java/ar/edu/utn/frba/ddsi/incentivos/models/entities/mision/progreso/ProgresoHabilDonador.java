package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;


@Getter
@Setter
@NoArgsConstructor
@Entity
@DiscriminatorValue("HABIL_DONADOR")
public class ProgresoHabilDonador extends ProgresoMision {

    @Column(name = "cantidad_bienes_ultima_donacion")
    private int cantidadDeBienesUltimaDonacion = 0;

    @Override
    public int getObjetivo() {
        return Math.addExact(getMision().getCantidadNecesaria(), 1);
    }

    @Override
    public void procesarDonacion(RegistroDonacion registroDonacion, Donacion donacionEntregada){

        if (isCompletada() || registroDonacion == null || registroDonacion.getDonaciones() == null) {
            return;
        }

        cantidadDeBienesUltimaDonacion =
                registroDonacion.getDonaciones().stream()
                        .filter(Objects::nonNull)
                        .filter(d -> d.getBienes() != null)
                        .flatMap(d -> d.getBienes().stream())
                        .filter(Objects::nonNull)
                        .mapToInt(ar.edu.utn.frba.ddsi.incentivos.models.entities.Bien::cantidadDonada)
                        .sum();

        actualizarProgreso(cantidadDeBienesUltimaDonacion);
    }
}
