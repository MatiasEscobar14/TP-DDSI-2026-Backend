package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import ar.edu.utn.frba.ddsi.donaciones.models.enums.EstadoDonacion;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Donacion {
    private Long id;
    private List<Bien> bienes;
    private SubCategoria subCategoria;
    private String descripcion;
    private PersonaHumana donanteHumano;
    private PersonaJuridica donanteJuridico;
    private Representante representante;
    private EntidadBeneficiaria entidadAsignada;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimaModificacion;
    private EstadoDonacion estado;

    public Donacion() {
        this.bienes = new ArrayList<>();
        this.fechaCreacion = LocalDateTime.now();
        this.fechaUltimaModificacion = LocalDateTime.now();
    }
}
