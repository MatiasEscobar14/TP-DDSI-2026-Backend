package ar.edu.utn.frba.ddsi.incentivos.models.analitica;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.*;

@Embeddable
@Getter
@EqualsAndHashCode
public class Periodo implements Serializable, Comparable<Periodo> {
    @Column(name = "anio", nullable = false)
    private int anio;
    @Column(name = "mes", nullable = false)
    private int mes;

    protected Periodo() {}

    public Periodo(int anio, int mes) {
        if (anio < 1 || anio > 9999 || mes < 1 || mes > 12)
            throw new IllegalArgumentException("Año o mes inválido");
        this.anio = anio;
        this.mes = mes;
    }
    public static Periodo de(LocalDate fecha) { return new Periodo(fecha.getYear(), fecha.getMonthValue()); }
    public LocalDateTime inicio() { return YearMonth.of(anio, mes).atDay(1).atStartOfDay(); }
    public LocalDateTime finExclusivo() { return inicio().plusMonths(1); }
    public Periodo anterior() { return de(inicio().minusMonths(1).toLocalDate()); }
    public Periodo siguiente() { return de(inicio().plusMonths(1).toLocalDate()); }
    public boolean contiene(LocalDateTime fecha) {
        return fecha != null && !fecha.isBefore(inicio()) && fecha.isBefore(finExclusivo());
    }
    public void exigirCerrado(Periodo actual) {
        if (compareTo(actual) >= 0) throw new IllegalArgumentException("Solo se persisten rankings de meses cerrados");
    }
    @Override public int compareTo(Periodo otro) { return inicio().compareTo(otro.inicio()); }
    @Override public String toString() { return YearMonth.of(anio, mes).toString(); }
}
