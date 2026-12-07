package com.portex.miantorcha.infraestructura.adaptador.repositorio;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositorioHistoricoPuntosMysqlTest {

    private JdbcTemplate jdbcTemplate;
    private RepositorioHistoricoPuntosMysql repositorio;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:puntos;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS mi_antorcha");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.historial_puntos_antorcha");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.antorcha");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.antorcha (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, id_usuario VARCHAR(50) NOT NULL UNIQUE)");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.historial_puntos_antorcha (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, id_antorcha BIGINT NOT NULL, " +
                "tipo_evento VARCHAR(40) NOT NULL, referencia VARCHAR(100) NOT NULL, " +
                "puntos_ganados_acumulados INT NOT NULL, puntos_perdidos_acumulados INT NOT NULL, " +
                "puntos_disponibles INT NOT NULL, UNIQUE (id_antorcha, tipo_evento, referencia))");
        jdbcTemplate.update("INSERT INTO mi_antorcha.antorcha (id_usuario) VALUES (?)", "usuario-1");

        repositorio = new RepositorioHistoricoPuntosMysql(
                new CustomNamedParameterJdbcTemplate(new NamedParameterJdbcTemplate(dataSource)));
    }

    @Test
    void acumulaGanadosYPerdidosSinPermitirSaldoNegativoNiDuplicarEventos() {
        assertTrue(repositorio.registrar("usuario-1", "ACTIVIDAD_HECHA", "1", 3, 0));
        assertTrue(repositorio.registrar("usuario-1", "INACTIVIDAD_SEMANAL", "2026-12-05", 0, 10));

        assertEquals(0, saldoDisponible());
        assertTrue(repositorio.registrar("usuario-1", "ACTIVIDAD_HECHA", "2", 8, 0));
        assertFalse(repositorio.registrar("usuario-1", "ACTIVIDAD_HECHA", "2", 8, 0));

        assertEquals(11, puntosAcumulados("puntos_ganados_acumulados"));
        assertEquals(10, puntosAcumulados("puntos_perdidos_acumulados"));
        assertEquals(1, saldoDisponible());
    }

    private int saldoDisponible() {
        return puntosAcumulados("puntos_disponibles");
    }

    private int puntosAcumulados(String columna) {
        return jdbcTemplate.queryForObject(
                "SELECT " + columna + " FROM mi_antorcha.historial_puntos_antorcha ORDER BY id DESC LIMIT 1",
                Integer.class);
    }
}
