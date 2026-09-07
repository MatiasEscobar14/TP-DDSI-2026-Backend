package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Embeddable
public class Foto {
    @Column(name = "link")
    private String link;
    @Column(name = "detalle")
    private String detalle;
    @Column(name = "tamanio")
    private String tamanio;
    @Column(name = "extension")
    private String extension;
    @Column(name = "fecha_de_carga")
    private LocalDateTime fechaDeCarga;
}
