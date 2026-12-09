package ar.edu.utn.frba.ddsi.logistica.models.entites.donaciones;
import ar.edu.utn.frba.ddsi.logistica.models.entites.logistica.Bien;

import ar.edu.utn.frba.ddsi.logistica.models.enums.EstadoDonacion;
import lombok.AllArgsConstructor;
import lombok.Data;
import ar.edu.utn.frba.ddsi.logistica.validators.EstadoDonacionValidator;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor
public class Donacion {
    private Long idDonacion;
    private Long registroDonacionId;
    public Donacion(Long id, List<Bien> bienes, EntidadBeneficiaria entidad, EstadoDonacion estado, Donante donante) {
        this.idDonacion = id; this.bienes = bienes; this.entidadDestino = entidad; this.estado = estado; this.donante = donante;
    }
    private List<Bien> bienes;
    private EntidadBeneficiaria entidadDestino;
    private EstadoDonacion estado;
    private Donante donante;

    // Al leer una donación externa se carga su estado inicial; los cambios posteriores se validan.
    public void setEstado(EstadoDonacion nuevoEstado) {
        if (nuevoEstado == null) throw new IllegalArgumentException("El estado de la donación es obligatorio");
        if (estado != null) validarCambioEstado(nuevoEstado);
        estado = nuevoEstado;
    }

    public void validarCambioEstado(EstadoDonacion nuevoEstado) {
        if (!EstadoDonacionValidator.esTransicionValida(estado, nuevoEstado)) {
            throw new IllegalStateException("No es posible pasar la donación de " + estado + " a " + nuevoEstado);
        }
    }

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

