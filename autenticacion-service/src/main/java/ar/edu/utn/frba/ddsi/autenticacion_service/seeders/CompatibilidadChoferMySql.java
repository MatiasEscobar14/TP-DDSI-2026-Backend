package ar.edu.utn.frba.ddsi.autenticacion_service.seeders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Ampliación aditiva de los ENUM heredados: ddl-auto=update no incorpora estos valores. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
@Slf4j
public class CompatibilidadChoferMySql implements CommandLineRunner {
    private final JdbcTemplate jdbc;

    @Override
    public void run(String... args) throws Exception {
        try (var connection = jdbc.getDataSource().getConnection()) {
            if (!"MySQL".equals(connection.getMetaData().getDatabaseProductName())) return;
        }
        // DDL fuera de la transacción del seeder: MySQL confirma ALTER TABLE implícitamente.
        agregarValor("usuarios", "rol", "CHOFER");
        agregarValor("usuario_permisos", "permiso", "INICIAR_RUTA");
    }

    private void agregarValor(String tabla, String columna, String valor) {
        var definiciones = jdbc.queryForList("""
                SELECT COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?
                """, tabla, columna);
        if (definiciones.size() != 1)
            throw new IllegalStateException("No se encontró la columna " + tabla + "." + columna);
        var definicion = definiciones.getFirst();
        String tipo = (String) definicion.get("COLUMN_TYPE");
        if (!tipo.startsWith("enum(") || tipo.contains("'" + valor + "'")) return;
        // Conserva orden y valores anteriores (también los ajenos al enum Java), nulabilidad y default.
        String ampliado = tipo.substring(0, tipo.length() - 1) + ",'" + valor + "')";
        String nullable = "YES".equals(definicion.get("IS_NULLABLE")) ? " NULL" : " NOT NULL";
        Object anterior = definicion.get("COLUMN_DEFAULT");
        String defecto = anterior == null ? "" : " DEFAULT '" + anterior.toString().replace("'", "''") + "'";
        jdbc.execute("ALTER TABLE `" + tabla + "` MODIFY COLUMN `" + columna + "` " + ampliado + nullable + defecto);
        log.info("Compatibilidad de chofer aplicada a {}.{}: añadido {}", tabla, columna, valor);
    }
}
