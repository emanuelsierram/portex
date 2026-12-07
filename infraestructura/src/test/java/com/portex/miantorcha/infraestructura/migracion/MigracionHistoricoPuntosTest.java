package com.portex.miantorcha.infraestructura.migracion;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MigracionHistoricoPuntosTest {

    @Test
    void migraLosPuntosHechosYInicializaEnCeroLasAntorchasSinActividad() throws SQLException {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:migracion-puntos;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("CREATE SCHEMA mi_antorcha");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.antorcha (" +
                "id BIGINT PRIMARY KEY, id_usuario VARCHAR(50) NOT NULL)");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.actividades (" +
                "id BIGINT PRIMARY KEY, id_usuario VARCHAR(50) NOT NULL, " +
                "estado VARCHAR(20) NOT NULL, puntos INT NOT NULL)");
        jdbcTemplate.update("INSERT INTO mi_antorcha.antorcha VALUES " +
                "(1, 'con-actividades'), (2, 'sin-actividades')");
        jdbcTemplate.update("INSERT INTO mi_antorcha.actividades VALUES " +
                "(1, 'con-actividades', 'HECHO', 7), " +
                "(2, 'con-actividades', 'HECHO', 5), " +
                "(3, 'con-actividades', 'POR_HACER', 20)");

        try (Connection connection = dataSource.getConnection()) {
            Path archivoMigracion = resolverMigracion();
            assertTrue(Files.exists(archivoMigracion), "No se encontró la migración V6");
            ScriptUtils.executeSqlScript(connection, new FileSystemResource(archivoMigracion));
        }

        assertEquals(12, puntos(jdbcTemplate, "con-actividades", "puntos_ganados_acumulados"));
        assertEquals(12, puntos(jdbcTemplate, "con-actividades", "puntos_disponibles"));
        assertEquals(0, puntos(jdbcTemplate, "con-actividades", "puntos_perdidos_acumulados"));
        assertEquals(0, puntos(jdbcTemplate, "sin-actividades", "puntos_ganados_acumulados"));
        assertEquals(0, puntos(jdbcTemplate, "sin-actividades", "puntos_disponibles"));
    }

    private Path resolverMigracion() {
        Path ruta = Paths.get("src", "main", "resources", "db", "migration",
                "V6__crear_historico_puntos_antorcha.sql");
        if (!Files.exists(ruta)) {
            ruta = Paths.get("..", "src", "main", "resources", "db", "migration",
                    "V6__crear_historico_puntos_antorcha.sql");
        }
        return ruta.toAbsolutePath();
    }

    private int puntos(JdbcTemplate jdbcTemplate, String usuario, String columna) {
        return jdbcTemplate.queryForObject("SELECT " + columna +
                        " FROM mi_antorcha.historial_puntos_antorcha h " +
                        "JOIN mi_antorcha.antorcha a ON a.id = h.id_antorcha WHERE a.id_usuario = ?",
                Integer.class, usuario);
    }
}
