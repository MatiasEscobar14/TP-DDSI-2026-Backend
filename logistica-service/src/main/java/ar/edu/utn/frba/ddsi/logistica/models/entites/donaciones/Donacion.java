package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class Donacion {
    private Long idDonacion;
    private List<Bien> bienes;
    private EntidadBeneficiaria entidadDestino;
    private EstadoDonacion estado;
    private Donante donante;

    public double calcularPesoTotalKg() {
        if (this.bienes == null) {
            return 0.0;
        }
        double pesoTotal = 0.0;

        for (Bien bien : this.bienes) {
            if (bien.getCantidad() != null && bien.getUnidad() != null) {
                double pesoDelBienKg;

                switch (bien.getUnidad()) {
                    case KILOGRAMO -> pesoDelBienKg = bien.getCantidad();
                    case GRAMO -> pesoDelBienKg = bien.getCantidad() / 1000.0;
                    case UNIDAD -> pesoDelBienKg = 0.0 * 1; // ver como se mide esto en kg
                    default -> pesoDelBienKg = 0.0;
                }

                pesoTotal = pesoTotal + pesoDelBienKg;
            }
        }

        return pesoTotal;
    }

}

