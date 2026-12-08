package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "misiones")
public class Mision {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre")
    private String nombre;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMision tipo;
    @Column(name = "cantidad_necesaria")
    private int cantidadNecesaria;
    @Column(nullable = false)
    private int orden;
    @Column(name = "nombreInsignia")
    private String nombreInsignia;
    @Column(name = "descripcionInsignia")
    private String descripcionInsignia;

    @Column(name = "categoria_donante")
    private String categoriaDonante = "Colaborador";

    public Mision(Long id, String nombre, TipoMision tipo, int cantidadNecesaria,
                  int orden, String nombreInsignia, String descripcionInsignia) {
        this(id, nombre, tipo, cantidadNecesaria, orden, nombreInsignia, descripcionInsignia, "Colaborador");
    }

    public boolean perteneceA(String categoria) {
        return categoria.equals(categoriaDonante == null ? "Colaborador" : categoriaDonante);
    }

    public Insignia crearInsigna() {
        Insignia insigna = new Insignia();
        insigna.setNombre(nombreInsignia);
        insigna.setDescripcion(descripcionInsignia);
        insigna.setVisible(true);
        insigna.setFechaOtorgamiento(LocalDate.now());
        return insigna;
    }
}
