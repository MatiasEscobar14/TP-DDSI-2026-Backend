package ar.edu.utn.frba.ddsi.autenticacion_service.seeders;

import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

/** Reinicia exclusivamente la base de demostracion al recrear el contenedor MySQL.
 * Se ejecuta antes de crear DataSource, Flyway y EntityManagerFactory.
 * Un reinicio del microservicio o del mismo contenedor MySQL conserva la base.
 */
@Configuration(proxyBeanMethods = false)
public class ReinicioSeeder {
    private static final Logger LOG = LoggerFactory.getLogger(ReinicioSeeder.class);
    private static final String BASE = "autenticacion_db";
    private static final String TABLA = "__demo_arranque";
    private static volatile String instanciaPreparada;

    @Bean
    public static BeanFactoryPostProcessor prepararBaseDemo(Environment environment) {
        return beanFactory -> preparar(environment);
    }

    private static URI destino(Environment env) {
        String url = env.getProperty("spring.datasource.url", "");
        if (!url.startsWith("jdbc:mysql://")) return null;
        URI uri = URI.create(url.substring(5));
        // Solo el MySQL del compose y la base exacta de este servicio.
        if (!"mysql".equalsIgnoreCase(uri.getHost()) || !("/" + BASE).equals(uri.getPath())) return null;
        return uri;
    }

    private static Connection conectar(Environment env, URI uri) throws SQLException {
        String url = "jdbc:mysql://" + uri.getRawAuthority() + "/";
        if (uri.getRawQuery() != null) url += "?" + uri.getRawQuery();
        return DriverManager.getConnection(url, env.getRequiredProperty("spring.datasource.username"),
                env.getRequiredProperty("spring.datasource.password"));
    }

    private static String instancia(Connection con) throws SQLException {
        try (var st = con.createStatement(); var rs = st.executeQuery("SELECT @@hostname")) {
            if (!rs.next()) throw new SQLException("No se pudo identificar MySQL");
            return rs.getString(1);
        }
    }

    private static void preparar(Environment env) {
        URI uri = destino(env);
        if (uri == null) return;
        try (var con = conectar(env, uri); var st = con.createStatement()) {
            String actual = instancia(con);
            st.execute("CREATE DATABASE IF NOT EXISTS `" + BASE + "`");
            st.execute("CREATE TABLE IF NOT EXISTS `" + BASE + "`.`" + TABLA + "` (id INT PRIMARY KEY, instancia VARCHAR(255) NOT NULL)");
            String anterior = null;
            try (var rs = st.executeQuery("SELECT instancia FROM `" + BASE + "`.`" + TABLA + "` WHERE id = 1")) {
                if (rs.next()) anterior = rs.getString(1);
            }
            if (!actual.equals(anterior)) {
                LOG.info("Reinicializando base de demostracion {} antes de Hibernate", BASE);
                st.execute("DROP DATABASE IF EXISTS `" + BASE + "`");
                st.execute("CREATE DATABASE `" + BASE + "`");
                st.execute("CREATE TABLE `" + BASE + "`.`" + TABLA + "` (id INT PRIMARY KEY, instancia VARCHAR(255) NOT NULL)");
            } else {
                LOG.info("Se conserva {}: misma instancia de MySQL", BASE);
            }
            instanciaPreparada = actual;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo preparar la base de demostracion " + BASE, e);
        }
    }

    /** Marca como completa solamente despues de ejecutar todos los runners/seeders. */
    @EventListener(ApplicationReadyEvent.class)
    public void marcarCargaCompleta(ApplicationReadyEvent event) {
        Environment env = event.getApplicationContext().getEnvironment();
        URI uri = destino(env);
        if (uri == null || instanciaPreparada == null) return;
        try (var con = conectar(env, uri)) {
            if (!instanciaPreparada.equals(instancia(con))) throw new IllegalStateException("MySQL cambio durante la carga de demo");
            try (var st = con.prepareStatement("REPLACE INTO `" + BASE + "`.`" + TABLA + "` (id, instancia) VALUES (1, ?)")) {
                st.setString(1, instanciaPreparada);
                st.executeUpdate();
            }
            LOG.info("Inicializacion de demostracion finalizada: {}", BASE);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo confirmar la carga de demostracion " + BASE, e);
        }
    }
}
