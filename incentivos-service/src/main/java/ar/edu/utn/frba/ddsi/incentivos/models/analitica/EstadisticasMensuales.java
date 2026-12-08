package ar.edu.utn.frba.ddsi.incentivos.models.analitica;

public record EstadisticasMensuales(Periodo periodo, int donaciones, int donacionesAnteriores) {
    public int diferencia() { return donaciones - donacionesAnteriores; }

    // No existe una variación porcentual finita cuando la base es cero y hay actividad nueva.
    public Double variacionPorcentual() {
        if (donacionesAnteriores == 0) return donaciones == 0 ? 0.0 : null;
        return Math.round(diferencia() * 10000.0 / donacionesAnteriores) / 100.0;
    }
}
