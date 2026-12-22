package com.portex.miantorcha.infraestructura.adaptador.dao.antorcha;

import com.portex.compartido.infraestructura.jbdc.CustomNamedParameterJdbcTemplate;
import com.portex.miantorcha.dominio.modelo.dto.DtoProgresoAntorcha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DaoAntorchaMysqlTest {

    private DaoAntorchaMysql dao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:progreso-antorcha;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS mi_antorcha");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.historial_puntos_antorcha");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.niveles_antorcha");
        jdbcTemplate.execute("DROP TABLE IF EXISTS mi_antorcha.antorcha");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.antorcha (" +
                "id BIGINT PRIMARY KEY, nivel INT NOT NULL, id_usuario VARCHAR(50) NOT NULL)");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.niveles_antorcha (" +
                "nivel INT PRIMARY KEY, puntos_minimos INT NOT NULL)");
        jdbcTemplate.execute("CREATE TABLE mi_antorcha.historial_puntos_antorcha (" +
                "id BIGINT PRIMARY KEY, id_antorcha BIGINT NOT NULL, puntos_disponibles INT NOT NULL)");
        jdbcTemplate.update("INSERT INTO mi_antorcha.antorcha VALUES (1, 0, 'usuario-1')");
        jdbcTemplate.update("INSERT INTO mi_antorcha.niveles_antorcha VALUES (0, 0), (1, 100), (2, 200)");
        jdbcTemplate.update("INSERT INTO mi_antorcha.historial_puntos_antorcha VALUES (1, 1, 49), (2, 1, 70)");

        dao = new DaoAntorchaMysql(
                new CustomNamedParameterJdbcTemplate(new NamedParameterJdbcTemplate(dataSource)));
    }

    @Test
    void calculaElNivelConLosPuntosDisponiblesDelHistorico() {
        DtoProgresoAntorcha progreso = dao.consultarProgresoAntorcha("usuario-1");

        assertEquals(70, progreso.getTotalPuntos());
        assertEquals(0, progreso.getNivel());
        assertEquals(0, progreso.getPuntosMinimosNivel());
        assertEquals(100, progreso.getPuntosSiguienteNivel());
        assertEquals(49, progreso.getPuntosAnteriores());
    }
}
