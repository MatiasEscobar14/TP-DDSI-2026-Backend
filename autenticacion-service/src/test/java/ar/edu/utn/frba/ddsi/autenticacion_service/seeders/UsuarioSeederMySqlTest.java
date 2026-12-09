package ar.edu.utn.frba.ddsi.autenticacion_service.seeders;

import ar.edu.utn.frba.ddsi.autenticacion_service.AutenticacionServiceApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** MySQL real, esquema exclusivo por prueba. Nunca utiliza autenticacion_db. */
@EnabledIfEnvironmentVariable(named = "MYSQL_SEEDER_TEST_URL", matches = ".+")
class UsuarioSeederMySqlTest {
    @Test void arrancaConEnumHeredadoYUsuariosExistentesYConfirmaAmbosChoferes() throws Exception {
        String servidor = System.getenv("MYSQL_SEEDER_TEST_URL");
        String usuario = System.getenv().getOrDefault("MYSQL_SEEDER_TEST_USER", "root");
        String clave = System.getenv().getOrDefault("MYSQL_SEEDER_TEST_PASSWORD", "12345678");
        String esquema = "test_chofer_" + UUID.randomUUID().toString().replace("-", "");
        try (var conexion = DriverManager.getConnection(servidor, usuario, clave); var sql = conexion.createStatement()) {
            sql.execute("CREATE DATABASE `" + esquema + "`");
            try {
                sql.execute("USE `" + esquema + "`");
                sql.execute("""
                        CREATE TABLE usuarios (
                        id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                        activo BIT NOT NULL, contrasenia VARCHAR(255) NOT NULL,
                        nombre_de_usuario VARCHAR(255) NOT NULL UNIQUE,
                        rol ENUM('ADMIN','DONANTE','DONANTE_HUMANO','DONANTE_JURIDICO','ENTIDAD_BENEFICIARIA') NOT NULL)
                        """);
                sql.execute("""
                        CREATE TABLE usuario_permisos (
                        usuario_id BIGINT NOT NULL,
                        permiso ENUM('ACTUALIZAR_ESTADO_DONACIONES','ADMINISTRAR_CAMIONES',
                        'ASIGNAR_ENTIDAD_A_DONACION','CONFIRMAR_RECEPCION_DONACION','CONSULTAR_INCENTIVOS',
                        'CONSULTAR_MISIONES_E_INSIGNIAS','CONSULTAR_NOTIFICACIONES','FILTRAR_DONACIONES_PROPIAS',
                        'IMPORTAR_DONANTES_CSV','REGISTRAR_DONACIONES_EN_DEPOSITO','REGISTRAR_DONANTES_EN_DEPOSITO',
                        'REGISTRAR_NECESIDADES','SEGUIR_ENTREGAS_MAPA','VER_DONACIONES_ASIGNADAS',
                        'VER_ENTIDADES_BENEFICIARIAS','VISUALIZAR_RANKINGS'))
                        """);
                sql.execute("INSERT INTO usuarios VALUES (42, 0, 'hash-original', 'admin@donatrack.test', 'DONANTE_HUMANO')");
                sql.execute("INSERT INTO usuario_permisos VALUES (42, 'CONSULTAR_NOTIFICACIONES')");
                // Reproduce la causa observada en el contenedor antes de aplicar la compatibilidad.
                assertThrows(SQLException.class, () -> sql.execute("INSERT INTO usuarios (activo,contrasenia,nombre_de_usuario,rol) VALUES (1,'x','chofer@donatrack.test','CHOFER')"));
                String url = servidor.replaceFirst("/([^/?]*)?(\\?.*)?$", "/" + esquema + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
                List<Map<String, Object>> primeraCarga = null;
                for (int inicio = 0; inicio < 2; inicio++) {
                    try (var app = new SpringApplicationBuilder(AutenticacionServiceApplication.class).run(
                            "--server.port=0", "--spring.datasource.url=" + url,
                            "--spring.datasource.username=" + usuario, "--spring.datasource.password=" + clave,
                            "--spring.jpa.hibernate.ddl-auto=update", "--seed.usuarios.contrasenia=asd123")) {
                        assertTrue(app.isActive());
                    }
                    // Otra conexión: comprueba COMMIT, no el estado del persistence context.
                    try (var verificacion = DriverManager.getConnection(url, usuario, clave); var consulta = verificacion.createStatement()) {
                        var filas = new ArrayList<Map<String, Object>>();
                        try (var rs = consulta.executeQuery("SELECT id, nombre_de_usuario, rol, contrasenia, activo FROM usuarios ORDER BY id")) {
                            while (rs.next()) filas.add(Map.of("id", rs.getLong(1), "usuario", rs.getString(2),
                                    "rol", rs.getString(3), "hash", rs.getString(4), "activo", rs.getBoolean(5)));
                        }
                        assertEquals(13, filas.size());
                        var original = filas.stream().filter(f -> f.get("usuario").equals("admin@donatrack.test")).findFirst().orElseThrow();
                        assertEquals(Map.of("id", 42L, "usuario", "admin@donatrack.test", "rol", "DONANTE_HUMANO",
                                "hash", "hash-original", "activo", false), original);
                        for (String nombre : List.of("chofer@donatrack.test", "chofer2@donatrack.test")) {
                            var chofer = filas.stream().filter(f -> f.get("usuario").equals(nombre)).findFirst().orElseThrow();
                            assertEquals("CHOFER", chofer.get("rol")); assertEquals(true, chofer.get("activo"));
                            assertTrue(new BCryptPasswordEncoder().matches("asd123", (String) chofer.get("hash")));
                            var permisos = new ArrayList<String>();
                            try (var rs = consulta.executeQuery("SELECT permiso FROM usuario_permisos WHERE usuario_id=" + chofer.get("id"))) {
                                while (rs.next()) permisos.add(rs.getString(1));
                            }
                            assertEquals(3, permisos.size());
                            assertEquals(Set.of("INICIAR_RUTA", "SEGUIR_ENTREGAS_MAPA", "CONSULTAR_NOTIFICACIONES"), new HashSet<>(permisos));
                        }
                        if (primeraCarga == null) primeraCarga = filas; else assertEquals(primeraCarga, filas);
                    }
                }
            } finally {
                sql.execute("DROP DATABASE `" + esquema + "`");
            }
        }
    }
}
