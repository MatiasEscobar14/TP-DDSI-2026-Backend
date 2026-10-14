package ar.edu.utn.frba.ddsi.donaciones.repositories.proyecciones;

/**
 * Resultado de las consultas agrupadas por mes de IDonacionRepository.
 */
public record ConteoMensual(Integer anio, Integer mes, Long cantidad) {
}
