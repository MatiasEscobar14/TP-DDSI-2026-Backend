package ar.edu.utn.frba.ddsi.incentivos.models.entities.progresoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Getter @Setter
@NoArgsConstructor
@Entity @Table(name = "progresos_categoria")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_categoria", discriminatorType = DiscriminatorType.STRING)
public abstract class ProgresoCategoria {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    @JoinTable(
            name = "progreso_categoria_misiones",
            joinColumns = @JoinColumn(name = "progreso_categoria_id"),
            inverseJoinColumns = @JoinColumn(name = "mision_id"))
    protected List<Mision> misionesNecesarias = new ArrayList<>();

    @Column(name = "fecha_nivel_maximo")
    protected LocalDateTime fechaDeNivelMaximo = null;

    public boolean actualizarEstado(Donante donante) {
        if (!todasLasMisionesCompletadas(donante)) return false;
        Optional<ProgresoCategoria> nueva = siguiente();
        nueva.ifPresent(donante::setProgresoCategoria);
        return nueva.isPresent();
    }

    protected abstract Optional<ProgresoCategoria> siguiente();

    public abstract String getNombreCategoria();

    public boolean todasLasMisionesCompletadas(Donante donante) {
        if (misionesNecesarias == null || misionesNecesarias.isEmpty()) {
            return false;
        }

        return misionesNecesarias.stream()
                .allMatch(mision -> donante.getProgresosMisiones().stream()
                        .anyMatch(progreso ->
                                progreso.getMision().getId()
                                        .equals(mision.getId())
                                        && progreso.isCompletada()));
    }
}
