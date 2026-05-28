package ar.edu.utn.frba.ddsi.incentivos.models.entities.estadoCategoria;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.observers.IObserver;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class EstadoCategoria {
    private String nombre;
    private List<Mision> misionesNecesarias = new ArrayList<>();
    @Setter
    private Mision misionActual;
    @Setter
    private LocalDateTime fechaDeNivelMaximo;

    public EstadoCategoria(String nombre) {
        this.nombre = nombre;
    }

    public void procesarDonacion(Donante donante, Donacion donacion, List<IObserver> observers) {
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
            actualizarEstado(donante, observers);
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

    abstract void actualizarEstado(Donante donante, List<IObserver> observers);
}
