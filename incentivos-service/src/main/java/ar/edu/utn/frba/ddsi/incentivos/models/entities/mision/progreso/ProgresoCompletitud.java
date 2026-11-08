package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso;


import ar.edu.utn.frba.ddsi.incentivos.models.entities.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import jakarta.persistence.*;
import lombok.Getter;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.*;


@Getter @Setter
@NoArgsConstructor
@Entity
@DiscriminatorValue("COMPLETITUD")
public class ProgresoCompletitud extends ProgresoMision {

    @ManyToMany
    @JoinTable(
            name = "progreso_completitud_categorias",
            joinColumns = @JoinColumn(name = "progreso_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id")
    )
    private Set<Categoria> categoriasDonadas = new HashSet<>();

    @Override
    public void procesarDonacion(RegistroDonacion registroDonacion, Donacion donacionEntregada) {

        if (isCompletada() || registroDonacion.getDonaciones() == null) {
            return;
        }

        for (Donacion donacion : registroDonacion.getDonaciones()) {
            if (donacion.getSubcategoria() == null
                    || donacion.getSubcategoria().getCategoria() == null) {
                continue;
            }

            categoriasDonadas.add(
                    donacion.getSubcategoria().getCategoria()
            );
        }

        actualizarProgreso(categoriasDonadas.size());
    }
}
