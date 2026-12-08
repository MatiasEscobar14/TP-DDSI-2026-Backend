package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "logros_pendientes")
@Getter
@NoArgsConstructor
public class LogroPendiente {
    public enum Tipo { MISION, CATEGORIA }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Donante donante;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Tipo tipo;
    @Column(nullable = false)
    private String detalle;
    // La insignia pertenece al progreso de misión. El outbox solo referencia su instancia persistida:
    // no debe crear otra mediante cascade, ni borrarla al retirar el evento publicado.
    @ManyToOne
    private ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia insignia;
    @Column(nullable = false)
    private LocalDateTime creado;

    public LogroPendiente(Donante donante, Tipo tipo, String detalle) {
        this(donante, tipo, detalle, null);
    }

    public LogroPendiente(Donante donante, Tipo tipo, String detalle,
            ar.edu.utn.frba.ddsi.incentivos.models.entities.Insignia insignia) {
        this.insignia = insignia;
        this.donante = donante;
        this.tipo = tipo;
        this.detalle = detalle;
        this.creado = LocalDateTime.now();
    }
}
