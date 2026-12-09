package ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.progreso;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.RegistroDonacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Objects;


@Getter @Setter
@NoArgsConstructor @Entity
@DiscriminatorValue("RACHA")
public class ProgresoRacha extends ProgresoMision {

    @Column(name = "ultimo_mes")
    private Integer ultimoMes = null;

    @Column(name = "ultimo_anio")
    private Integer ultimoAnio = null;

    @Column(name = "racha_actual")
    private int rachaActual = 0;

    @Override
    public void actualizarVigencia(LocalDate hoy) {
        if (!isCompletada() && ultimoMes != null && ultimoAnio != null
                && YearMonth.from(hoy).isAfter(YearMonth.of(ultimoAnio, ultimoMes).plusMonths(1))) {
            rachaActual = 0;
            setProgresoActual(0);
        }
    }

    @Override
    public void procesarDonacion(RegistroDonacion registroDonacion, Donacion donacionEntregada) {

        if (isCompletada() || registroDonacion == null || registroDonacion.getDonaciones() == null
                || registroDonacion.getDonaciones().isEmpty()) {
            return;
        }

        LocalDate fecha = registroDonacion.getDonaciones().stream()
                .filter(Objects::nonNull)
                .map(Donacion::getFechaCreacion)
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .min(LocalDate::compareTo)
                .orElse(null);

        if (fecha == null) {
            return;
        }

        YearMonth mesDonacion = YearMonth.from(fecha);
        if (ultimoMes != null && ultimoAnio != null
                && mesDonacion.isBefore(YearMonth.of(ultimoAnio, ultimoMes))) return;

        int mes = fecha.getMonthValue();
        int anio = fecha.getYear();

        if (ultimoMes == null || ultimoAnio == null) {
            rachaActual = 1;
        } else if (anio == ultimoAnio && mes == ultimoMes) {
            return;
        } else if (YearMonth.of(anio, mes)
                .equals(YearMonth.of(ultimoAnio, ultimoMes).plusMonths(1))) {
            rachaActual++;
        } else {
            rachaActual = 1;
        }

        ultimoMes = mes;
        ultimoAnio = anio;

        setProgresoActual(rachaActual);
        actualizarVigencia(LocalDate.now());
        verificarCompletitud();
    }
}
