package ar.edu.utn.frba.ddsi.donaciones.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Medición del bulto completo de una donación, sin inferir densidades de los bienes. */
@Entity
@Table(name = "medidas_logisticas_donacion")
@Getter
@NoArgsConstructor
public class MedidasLogisticas {
    @Id private Long donacionId;
    private Double pesoTotalKg;
    private Double volumenTotalM3;

    public MedidasLogisticas(Long id, Double peso, Double volumen) {
        if (id == null || peso == null || volumen == null || !Double.isFinite(peso)
                || !Double.isFinite(volumen) || peso < 0.01 || volumen < 0.01)
            throw new IllegalArgumentException("Peso y volumen medidos deben ser finitos y al menos 0.01");
        donacionId = id;
        pesoTotalKg = peso;
        volumenTotalM3 = volumen;
    }
}
