package ar.edu.utn.frba.ddsi.donaciones.dto.output;

/**
 * Datos publicos de la entidad a la que se asigno una donacion: alcanzan para mostrarla
 * en el detalle y ubicarla en el mapa.
 */
public record EntidadAsignadaDTO(
    Long id,
    String razonSocial,
    String ciudad,
    String provincia,
    Double latitud,
    Double longitud
) {}
