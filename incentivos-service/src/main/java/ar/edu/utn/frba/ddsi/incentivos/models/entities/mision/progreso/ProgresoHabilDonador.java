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
    public void procesarDonacion(RegistroDonacion registroDonacion, Donacion donacionEntregada){

        if (isCompletada() || registroDonacion.getDonaciones() == null) {
            return;
        }

        cantidadDeBienesUltimaDonacion =
                registroDonacion.getDonaciones().stream()
                        .filter(Objects::nonNull)
                        .filter(d -> d.getBienes() != null)
                        .mapToInt(d -> d.getBienes().size())
                        .sum();

        actualizarProgreso(cantidadDeBienesUltimaDonacion);
    }
}
