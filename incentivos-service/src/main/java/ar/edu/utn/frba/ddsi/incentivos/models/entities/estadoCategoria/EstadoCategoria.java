package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "estados_categoria")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class EstadoCategoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre",  nullable = false)
    private String nombre;
    @OneToMany
    @JoinColumn(name = "estado_categoria_id", nullable = false)
    private List<Mision> misionesNecesarias = new ArrayList<>();
    @Transient
    private Mision misionActual;
    @Setter
    @Column(name = "fecha_nivel_maximo")
    private LocalDateTime fechaDeNivelMaximo;

    public EstadoCategoria(String nombre) {
        this.nombre = nombre;
    }

    public void procesarDonacion(Donante donante, Donacion donacion) {
        if(misionActual == null){
            this.misionActual = misionesNecesarias.get(0);
        }

        this.misionActual.procesarDonacion(donacion);

        if(!misionActual.getCompletada()){
            return;
        }

        donante.agregarMisionCompletada(misionActual);
        donante.otorgarInsignia(misionActual.otorgarInsignia());

        if(todasLasMisionesCompletadas()){
            actualizarEstado(donante);
            return;
        }

        this.misionActual = siguienteMision();
    }

    public Boolean todasLasMisionesCompletadas(){
        return misionesNecesarias.stream()
                .allMatch(Mision::misionCompletada);
    }

    public Mision siguienteMision(){
        return misionesNecesarias.stream()
                .filter(mision -> !mision.misionCompletada())
                .findFirst().orElse(null);
    }

    public void setMisionesNecesarias(List<Mision> misionesNecesarias) {
        this.misionesNecesarias.addAll(misionesNecesarias);
    }

    abstract void actualizarEstado(Donante donante);
}
