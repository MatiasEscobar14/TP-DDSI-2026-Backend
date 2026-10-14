package ar.edu.utn.frba.ddsi.donaciones.seeders;

/**
 * Ids de los usuarios que crea UsuarioSeeder de autenticacion-service, en el mismo orden, sobre una base vacía.
 * Cada persona o entidad del seeder queda vinculada a su usuario (usuario_id es obligatorio).
 * Si se agrega un usuario acá, hay que agregarlo también en UsuarioSeeder.
 */
final class UsuariosSeeder {

  // 1 es el administrador, que no tiene persona ni entidad
  static final long JUAN_PEREZ = 2L;
  static final long CARLOS_GOMEZ = 3L;
  static final long MERCADO_LIBRE = 4L;
  static final long FUNDACION_SOLIDARIA = 5L;
  static final long COMEDOR_LOS_PIBES = 6L;
  static final long ESCUELA_RURAL_12 = 7L;
  static final long CENTRO_COMUNITARIO_GUEMES = 8L;
  static final long MERENDERO_MANOS_UNIDAS = 9L;
  static final long HOGAR_DEL_VALLE = 10L;
  static final long RED_SOLIDARIA_NORTE = 11L;

  private UsuariosSeeder() {
  }
}
