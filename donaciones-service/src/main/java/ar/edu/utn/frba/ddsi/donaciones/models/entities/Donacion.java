package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import java.time.LocalDate;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Donacion {
    private List<Bien> bienes;
    private SubCategoria subCategoria;
    private String descripcion;
    private PersonaHumana donanteHumano;
    private PersonaJuridica donanteJuridico;
    private Representante representante;
    private LocalDate fecha;
    private boolean recibida;
}
